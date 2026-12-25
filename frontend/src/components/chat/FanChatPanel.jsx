import { useEffect, useRef, useState } from 'react';
import { Link } from 'react-router-dom';
import { MessageCircle, Send, ShieldAlert } from 'lucide-react';
import { chatApi } from '../../api/chatApi';
import { useAuth } from '../../context/AuthContext';
import { extractApiError, formatTime } from '../../utils/formatters';

export default function FanChatPanel({ matchId, messages = [], setMessages }) {
  const { user, isAuthenticated } = useAuth();
  const [content, setContent] = useState('');
  const [sending, setSending] = useState(false);
  const [feedback, setFeedback] = useState(null);
  const scrollRef = useRef(null);

  useEffect(() => {
    if (scrollRef.current) {
      scrollRef.current.scrollTop = scrollRef.current.scrollHeight;
    }
  }, [messages.length]);

  const handleSubmit = async (e) => {
    e.preventDefault();
    const trimmed = content.trim();
    if (!trimmed || sending) return;

    setSending(true);
    setFeedback(null);
    try {
      const saved = await chatApi.sendMessage(matchId, trimmed);
      setMessages?.((prev) => (prev.some((m) => m.id === saved.id) ? prev : [...prev, saved]));
      setContent('');
    } catch (err) {
      const status = err.response?.status;
      const msg = extractApiError(err, 'Unable to send message.');
      setFeedback({
        type: status === 422 ? 'moderation' : status === 429 ? 'ratelimit' : 'error',
        message: msg,
      });
    } finally {
      setSending(false);
    }
  };

  return (
    <div className="kb-card d-flex flex-column overflow-hidden">
      <div className="p-3 border-bottom d-flex align-items-center justify-content-between">
        <div className="d-flex align-items-center gap-2">
          <MessageCircle size={18} style={{ color: '#00A86B' }} />
          <h6 className="fw-bold mb-0">Live Fan Chat</h6>
        </div>
        <span className="badge bg-light text-muted border" style={{ fontSize: '0.68rem' }}>
          AI Moderated · 5 msg / 10s
        </span>
      </div>

      <div ref={scrollRef} className="p-3 kb-scroll-panel d-flex flex-column gap-2" style={{ minHeight: 240 }}>
        {messages.length === 0 ? (
          <div className="text-center text-muted small my-auto py-4">
            No messages yet. Kick off the match conversation!
          </div>
        ) : (
          messages.map((m) => {
            const isOwn = user && m.userId === user.id;
            return (
              <div key={m.id} className={`kb-chat-bubble ${isOwn ? 'kb-chat-bubble-own' : ''}`}>
                <div className="d-flex align-items-center justify-content-between gap-2 mb-1">
                  <div className="d-flex align-items-center gap-1">
                    <span className="fw-bold small" style={{ color: '#101B35' }}>
                      {m.username}
                    </span>
                    {m.userRole === 'ADMIN' && (
                      <span className="badge rounded-pill" style={{ backgroundColor: '#101B35', color: '#B6F23A', fontSize: '0.62rem' }}>
                        ADMIN
                      </span>
                    )}
                  </div>
                  <span className="text-muted" style={{ fontSize: '0.68rem' }}>
                    {formatTime(m.createdAt)}
                  </span>
                </div>
                <div className="small text-break">{m.content}</div>
              </div>
            );
          })
        )}
      </div>

      <div className="p-3 border-top bg-light">
        {feedback && (
          <div
            className={`alert py-2 px-3 small mb-2 d-flex align-items-start gap-2 ${
              feedback.type === 'ratelimit' ? 'alert-warning' : 'alert-danger'
            }`}
            role="alert"
          >
            <ShieldAlert size={16} className="mt-1 flex-shrink-0" />
            <div>
              <strong>
                {feedback.type === 'moderation'
                  ? 'Message Rejected (HTTP 422): '
                  : feedback.type === 'ratelimit'
                  ? 'Rate Limit Reached: '
                  : 'Error: '}
              </strong>
              {feedback.message}
            </div>
          </div>
        )}

        {isAuthenticated ? (
          <form onSubmit={handleSubmit} className="d-flex gap-2">
            <input
              type="text"
              className="form-control form-control-sm"
              placeholder="Share your take on the match…"
              value={content}
              onChange={(e) => setContent(e.target.value)}
              maxLength={500}
              disabled={sending}
              aria-label="Chat message"
            />
            <button
              type="submit"
              className="btn btn-kb-green btn-sm px-3 d-inline-flex align-items-center gap-1"
              disabled={sending || !content.trim()}
              aria-label="Send message"
            >
              <Send size={14} />
            </button>
          </form>
        ) : (
          <div className="text-center small text-muted">
            <Link to="/login" className="fw-semibold text-success text-decoration-none">
              Sign in
            </Link>{' '}
            to join the live match chat.
          </div>
        )}
      </div>
    </div>
  );
}
