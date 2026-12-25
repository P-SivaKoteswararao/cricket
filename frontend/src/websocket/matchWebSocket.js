import { WS_BASE_URL } from '../constants/config';
import { getStoredToken } from '../utils/storage';

/**
 * Dedicated WebSocket manager implementing:
 * - Native WebSocket connection to /ws?matchId={id}&since={seq}
 * - Automatic exponential-backoff reconnection
 * - Sequence-based missed-ball replay & deduplication
 * - Heartbeat ping/pong
 */
export class MatchWebSocketClient {
  constructor(matchId, initialSince = 0) {
    this.matchId = matchId;
    this.lastSeq = Number.isFinite(initialSince) ? initialSince : 0;
    this.ws = null;
    this.closedManually = false;
    this.reconnectAttempts = 0;
    this.reconnectTimer = null;
    this.heartbeatTimer = null;
    this.seenSeqs = new Set();
    this.listeners = new Set();
    this.statusListeners = new Set();
    this.status = 'disconnected';
  }

  setLastSeq(seq) {
    if (typeof seq === 'number' && seq > this.lastSeq) {
      this.lastSeq = seq;
    }
  }

  onMessage(handler) {
    this.listeners.add(handler);
    return () => this.listeners.delete(handler);
  }

  onStatus(handler) {
    this.statusListeners.add(handler);
    handler(this.status);
    return () => this.statusListeners.delete(handler);
  }

  emitStatus(next) {
    this.status = next;
    this.statusListeners.forEach((fn) => fn(next));
  }

  connect() {
    if (this.closedManually) return;
    this.clearTimers();

    const token = getStoredToken();
    const params = new URLSearchParams({
      matchId: this.matchId,
      since: String(this.lastSeq),
    });
    if (token) {
      params.set('token', token);
    }

    const url = `${WS_BASE_URL}?${params.toString()}`;
    this.emitStatus(this.reconnectAttempts > 0 ? 'reconnecting' : 'connecting');

    try {
      this.ws = new WebSocket(url);
    } catch {
      this.scheduleReconnect();
      return;
    }

    this.ws.onopen = () => {
      this.reconnectAttempts = 0;
      this.emitStatus('connected');
      this.startHeartbeat();
    };

    this.ws.onmessage = (event) => {
      try {
        const msg = JSON.parse(event.data);
        if (msg.type === 'PONG') return;

        if (msg.type === 'BALL' && typeof msg.seq === 'number') {
          if (this.seenSeqs.has(msg.seq)) {
            return; // Deduplicate across replay buffer boundaries
          }
          this.seenSeqs.add(msg.seq);
          if (this.seenSeqs.size > 600) {
            const first = this.seenSeqs.values().next().value;
            this.seenSeqs.delete(first);
          }
          this.setLastSeq(msg.seq);
        }

        this.listeners.forEach((fn) => fn(msg));
      } catch {
        // Ignore malformed frame
      }
    };

    this.ws.onclose = () => {
      this.stopHeartbeat();
      if (!this.closedManually) {
        this.emitStatus('reconnecting');
        this.scheduleReconnect();
      } else {
        this.emitStatus('disconnected');
      }
    };

    this.ws.onerror = () => {
      // onclose will trigger reconnection
    };
  }

  startHeartbeat() {
    this.stopHeartbeat();
    this.heartbeatTimer = window.setInterval(() => {
      if (this.ws && this.ws.readyState === WebSocket.OPEN) {
        this.ws.send('PING');
      }
    }, 20000);
  }

  stopHeartbeat() {
    if (this.heartbeatTimer) {
      window.clearInterval(this.heartbeatTimer);
      this.heartbeatTimer = null;
    }
  }

  scheduleReconnect() {
    this.clearTimers();
    const delay = Math.min(1000 * Math.pow(1.6, this.reconnectAttempts), 10000);
    this.reconnectAttempts += 1;
    this.reconnectTimer = window.setTimeout(() => this.connect(), delay);
  }

  clearTimers() {
    this.stopHeartbeat();
    if (this.reconnectTimer) {
      window.clearTimeout(this.reconnectTimer);
      this.reconnectTimer = null;
    }
  }

  disconnect() {
    this.closedManually = true;
    this.clearTimers();
    if (this.ws) {
      try {
        this.ws.close();
      } catch {
        // ignore
      }
      this.ws = null;
    }
    this.emitStatus('disconnected');
  }
}
