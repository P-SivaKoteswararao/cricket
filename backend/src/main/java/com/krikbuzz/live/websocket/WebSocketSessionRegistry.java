package com.krikbuzz.live.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

@Component
public class WebSocketSessionRegistry {

    private static final Logger log = LoggerFactory.getLogger(WebSocketSessionRegistry.class);

    public static final class ClientSession {
        private final WebSocketSession session;
        private final String matchId;
        private final String username;
        private final Instant connectedAt;
        private volatile boolean replaying = true;
        private volatile long lastSentSeq = 0L;
        private final Queue<WsMessageDto> replayBuffer = new ConcurrentLinkedQueue<>();

        public ClientSession(WebSocketSession session, String matchId, String username, long sinceSeq) {
            this.session = session;
            this.matchId = matchId;
            this.username = username;
            this.connectedAt = Instant.now();
            this.lastSentSeq = sinceSeq;
        }

        public WebSocketSession getSession() { return session; }
        public String getMatchId() { return matchId; }
        public String getUsername() { return username; }
        public Instant getConnectedAt() { return connectedAt; }
        public boolean isReplaying() { return replaying; }
        public void setReplaying(boolean replaying) { this.replaying = replaying; }
        public long getLastSentSeq() { return lastSentSeq; }
        public void setLastSentSeq(long lastSentSeq) { this.lastSentSeq = lastSentSeq; }
        public Queue<WsMessageDto> getReplayBuffer() { return replayBuffer; }
    }

    public record ConnectedClientInfo(
            String sessionId,
            String matchId,
            String username,
            long lastSentSeq,
            Instant connectedAt
    ) {}

    private final Map<String, Map<String, ClientSession>> sessionsByMatch = new ConcurrentHashMap<>();
    private final ObjectMapper objectMapper;

    public WebSocketSessionRegistry(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public ClientSession register(String matchId, WebSocketSession session, String username, long sinceSeq) {
        ClientSession client = new ClientSession(session, matchId, username, sinceSeq);
        sessionsByMatch
                .computeIfAbsent(matchId, k -> new ConcurrentHashMap<>())
                .put(session.getId(), client);
        log.debug("WS connected: session={} match={} user={} since={}", session.getId(), matchId, username, sinceSeq);
        return client;
    }

    public void unregister(String matchId, String sessionId) {
        Map<String, ClientSession> matchSessions = sessionsByMatch.get(matchId);
        if (matchSessions != null) {
            matchSessions.remove(sessionId);
            if (matchSessions.isEmpty()) {
                sessionsByMatch.remove(matchId);
            }
        }
    }

    public void sendDirect(ClientSession client, WsMessageDto message) {
        WebSocketSession session = client.getSession();
        if (!session.isOpen()) return;
        try {
            String json = objectMapper.writeValueAsString(message);
            synchronized (session) {
                if (session.isOpen()) {
                    session.sendMessage(new TextMessage(json));
                }
            }
            if (message.seq() != null && message.seq() > client.getLastSentSeq()) {
                client.setLastSentSeq(message.seq());
            }
        } catch (IOException e) {
            log.debug("Failed to send WS message to {}: {}", session.getId(), e.getMessage());
        }
    }

    public void broadcast(String matchId, WsMessageDto message) {
        Map<String, ClientSession> matchSessions = sessionsByMatch.get(matchId);
        if (matchSessions == null || matchSessions.isEmpty()) return;

        for (ClientSession client : matchSessions.values()) {
            if (!client.getSession().isOpen()) {
                matchSessions.remove(client.getSession().getId());
                continue;
            }
            if (client.isReplaying()) {
                if ("BALL".equals(message.type())) {
                    client.getReplayBuffer().add(message);
                }
                continue;
            }
            if ("BALL".equals(message.type()) && message.seq() != null && message.seq() <= client.getLastSentSeq()) {
                continue;
            }
            sendDirect(client, message);
        }
    }

    public int getTotalConnectedCount() {
        return sessionsByMatch.values().stream().mapToInt(Map::size).sum();
    }

    public int getConnectedCountForMatch(String matchId) {
        Map<String, ClientSession> map = sessionsByMatch.get(matchId);
        return map == null ? 0 : map.size();
    }

    public List<ConnectedClientInfo> getConnectedClients() {
        List<ConnectedClientInfo> list = new ArrayList<>();
        for (Map<String, ClientSession> map : sessionsByMatch.values()) {
            for (ClientSession cs : map.values()) {
                list.add(new ConnectedClientInfo(
                        cs.getSession().getId(),
                        cs.getMatchId(),
                        cs.getUsername(),
                        cs.getLastSentSeq(),
                        cs.getConnectedAt()
                ));
            }
        }
        list.sort(Comparator.comparing(ConnectedClientInfo::connectedAt).reversed());
        return list;
    }
}
