import { useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { LogIn } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';
import { extractApiError } from '../utils/formatters';

export default function LoginPage() {
  const { login } = useAuth();
  const { addToast } = useToast();
  const navigate = useNavigate();
  const location = useLocation();

  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState(null);

  const destination = location.state?.from?.pathname || '/';

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError(null);
    if (!email.trim() || !password) {
      setError('Please enter both your email and password.');
      return;
    }

    setSubmitting(true);
    try {
      const user = await login(email.trim(), password);
      addToast(`Welcome back, ${user.displayName}!`, 'success');
      navigate(user.role === 'ADMIN' ? '/admin' : destination, { replace: true });
    } catch (err) {
      setError(extractApiError(err, 'Invalid email or password.'));
    } finally {
      setSubmitting(false);
    }
  };

  const fillDemo = (demoEmail, demoPass) => {
    setEmail(demoEmail);
    setPassword(demoPass);
    setError(null);
  };

  return (
    <div className="container py-5">
      <div className="kb-card p-4 p-md-5 mx-auto" style={{ maxWidth: 460 }}>
        <div className="text-center mb-4">
          <span className="kb-brand-mark mx-auto mb-3" style={{ width: 46, height: 46, fontSize: '1.05rem' }}>
            KB
          </span>
          <h1 className="h4 fw-bold mb-1">Sign in to Krikbuzz Live</h1>
          <p className="text-muted small mb-0">
            Predict overs, join match chat, and compete on the live leaderboard.
          </p>
        </div>

        {error && (
          <div className="alert alert-danger py-2 small" role="alert">
            {error}
          </div>
        )}

        <form onSubmit={handleSubmit} className="d-flex flex-column gap-3" noValidate>
          <div>
            <label htmlFor="loginEmail" className="form-label small fw-semibold">
              Email address
            </label>
            <input
              id="loginEmail"
              type="email"
              className="form-control"
              placeholder="you@example.com"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              autoComplete="email"
              required
            />
          </div>

          <div>
            <label htmlFor="loginPassword" className="form-label small fw-semibold">
              Password
            </label>
            <input
              id="loginPassword"
              type="password"
              className="form-control"
              placeholder="Enter your password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              autoComplete="current-password"
              required
            />
          </div>

          <button
            type="submit"
            className="btn btn-kb-green py-2 d-inline-flex align-items-center justify-content-center gap-2 mt-1"
            disabled={submitting}
          >
            <LogIn size={17} />
            {submitting ? 'Signing in…' : 'Sign In'}
          </button>
        </form>

        <div className="mt-4 pt-3 border-top">
          <div className="text-muted small fw-semibold mb-2 text-center">Quick Demo Accounts</div>
          <div className="d-flex gap-2">
            <button
              type="button"
              className="btn btn-outline-secondary btn-sm flex-fill"
              onClick={() => fillDemo('viratfan@krikbuzz.live', 'Fan@123')}
            >
              Demo Fan
            </button>
            <button
              type="button"
              className="btn btn-outline-dark btn-sm flex-fill"
              onClick={() => fillDemo('admin@krikbuzz.live', 'Admin@123')}
            >
              Demo Admin
            </button>
          </div>
        </div>

        <p className="text-center small text-muted mt-4 mb-0">
          Don&apos;t have an account?{' '}
          <Link to="/signup" className="fw-semibold text-decoration-none" style={{ color: '#00A86B' }}>
            Create one
          </Link>
        </p>
      </div>
    </div>
  );
}
