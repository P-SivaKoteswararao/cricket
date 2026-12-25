import { useState } from 'react';
import { Bot, Send, Sparkles } from 'lucide-react';
import { aiApi } from '../../api/aiApi';
import { extractApiError } from '../../utils/formatters';

const SUGGESTED_QUESTIONS = [
  'Who is the top scorer?',
  'What is the current run rate?',
  'How many wickets have fallen?',
  'What happened in the previous over?',
  'How many boundaries have been scored?',
];

export default function AskMatchPanel({ matchId }) {
  const [question, setQuestion] = useState('');
  const [history, setHistory] = useState([
    {
      id: 'welcome',
      role: 'assistant',
      text: 'Ask me anything about this match! Every answer is grounded strictly in live PostgreSQL match stats—no invented numbers.',
      provider: 'grounded',
    },
  ]);
  const [loading, setLoading] = useState(false);

  const sendQuestion = async (qText) => {
    const trimmed = qText.trim();
    if (!trimmed || loading) return;

    const userMsg = { id: `u-${Date.now()}`, role: 'user', text: trimmed };
    setHistory((prev) => [...prev, userMsg]);
    setQuestion('');
    setLoading(true);

    try {
      const res = await aiApi.ask(matchId, trimmed);
      setHistory((prev) => [
        ...prev,
        {
          id: `a-${Date.now()}`,
          role: 'assistant',
          text: res.answer,
          provider: res.provider,
        },
      ]);
    } catch (err) {
      setHistory((prev) => [
        ...prev,
        {
          id: `e-${Date.now()}`,
          role: 'assistant',
          text: extractApiError(err, 'Unable to query match data right now.'),
          error: true,
        },
      ]);
    } finally {
      setLoading(false);
    }
  };

  const handleSubmit = (e) => {
    e.preventDefault();
    sendQuestion(question);
  };

  return (
    <div className="kb-card d-flex flex-column overflow-hidden">
      <div className="p-3 d-flex align-items-center justify-content-between text-white" style={{ backgroundColor: '#101B35' }}>
        <div className="d-flex align-items-center gap-2">
          <Sparkles size={18} style={{ color: '#B6F23A' }} />
          <div>
            <h6 className="fw-bold mb-0">Ask the Match</h6>
            <div className="text-white-50" style={{ fontSize: '0.68rem' }}>
              AI Assistant · Grounded in live DB stats
            </div>
          </div>
        </div>
        <Bot size={20} style={{ color: '#B6F23A' }} />
      </div>

      {/* Quick chips */}
      <div className="p-2 px-3 border-bottom bg-light d-flex gap-1 overflow-auto" style={{ scrollbarWidth: 'none' }}>
        {SUGGESTED_QUESTIONS.map((q) => (
          <button
            key={q}
            type="button"
            onClick={() => sendQuestion(q)}
            disabled={loading}
            className="btn btn-sm btn-white bg-white border rounded-pill text-nowrap flex-shrink-0"
            style={{ fontSize: '0.72rem' }}
          >
            {q}
          </button>
        ))}
      </div>

      {/* Messages */}
      <div className="p-3 kb-scroll-panel d-flex flex-column gap-2" style={{ minHeight: 200, maxHeight: 300 }}>
        {history.map((item) => (
          <div
            key={item.id}
            className={`p-2 px-3 rounded-3 small ${
              item.role === 'user'
                ? 'align-self-end text-white'
                : item.error
                ? 'bg-danger-subtle text-danger'
                : 'bg-light text-dark'
            }`}
            style={{
              maxWidth: '90%',
              backgroundColor: item.role === 'user' ? '#101B35' : undefined,
            }}
          >
            <div>{item.text}</div>
            {item.role === 'assistant' && item.provider && !item.error && (
              <div className="text-muted mt-1" style={{ fontSize: '0.64rem' }}>
                Verified · {item.provider}
              </div>
            )}
          </div>
        ))}
        {loading && (
          <div className="small text-muted fst-italic">Checking live match statistics…</div>
        )}
      </div>

      <form onSubmit={handleSubmit} className="p-3 border-top bg-light d-flex gap-2">
        <input
          type="text"
          className="form-control form-control-sm"
          placeholder="Ask about top scorer, run rate, wickets…"
          value={question}
          onChange={(e) => setQuestion(e.target.value)}
          maxLength={300}
          disabled={loading}
          aria-label="Ask the Match AI question"
        />
        <button
          type="submit"
          className="btn btn-kb-navy btn-sm px-3"
          disabled={loading || !question.trim()}
          aria-label="Ask AI"
        >
          <Send size={14} />
        </button>
      </form>
    </div>
  );
}
