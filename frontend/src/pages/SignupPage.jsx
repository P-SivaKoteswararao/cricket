import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { UserPlus } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';
import { extractApiError } from '../utils/formatters';

export default function SignupPage() {
  const { signup } = useAuth();
  const { addToast } = useToast();
  const navigate = useNavigate();

  const [form, setForm] = useState({
    displayName: '',
    username: '',
    email: '',
    password: '',
  });
  const [fieldErrors, setFieldErrors] = useState({});
  const [error, setError] = useState(null);
  const [submitting, setSubmitting] = useState(false);

  const handleChange = (field) => (e) => {
    setForm((prev) => ({ ...prev, [field]: e.target.value }));
    setFieldErrors((prev) => ({ ...prev, [field]: null }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError(null);
    setFieldErrors({});

    const nextErrors = {};
    if (form.displayName.trim().length < 2) nextErrors.displayName = 'Display name must be at least 2 characters.';
    if (form.username.trim().length < 3) nextErrors.username = 'Username must be at least 3 characters.';
    if (!form.email.includes('@')) nextErrors.email = 'Please enter a valid email address.';
    if (form.password.length < 6) nextErrors.password = 'Password must be at least 6 characters.';
    if (Object.keys(nextErrors).length > 0) {
      setFieldErrors(nextErrors);
      return;
    }

    setSubmitting(true);
    try {
      const user = await signup({
        displayName: form.displayName.trim(),
        username: form.username.trim(),
        email: form.email.trim(),
        password: form.password,
      });
      addToast(`Welcome to Krikbuzz Live, ${user.displayName}!`, 'success');
      navigate('/', { replace: true });
    } catch (err) {
      const data = err.response?.data;
      if (data?.fieldErrors) setFieldErrors(data.fieldErrors);
      setError(extractApiError(err, 'Unable to create your account.'));
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="container py-5">
      <div className="kb-card p-4 p-md-5 mx-auto" style={{ maxWidth: 480 }}>
        <div className="text-center mb-4">
          <span className="kb-brand-mark mx-auto mb-3" style={{ width: 46, height: 46, fontSize: '1.05rem' }}>
            KB
          </span>
          <h1 className="h4 fw-bold mb-1">Create Fan Account</h1>
          <p className="text-muted small mb-0">
            Start predicting live overs and climb the Krikbuzz Live leaderboard.
          </p>
        </div>

        {error && (
          <div className="alert alert-danger py-2 small" role="alert">
            {error}
          </div>
        )}

        <form onSubmit={handleSubmit} className="d-flex flex-column gap-3" noValidate>
          <div>
            <label htmlFor="signupName" className="form-label small fw-semibold">Full Name</label>
            <input
              id="signupName"
              type="text"
              className={`form-control ${fieldErrors.displayName ? 'is-invalid' : ''}`}
              placeholder="e.g. Rohan Sharma"
              value={form.displayName}
              onChange={handleChange('displayName')}
            />
            {fieldErrors.displayName && <div className="invalid-feedback">{fieldErrors.displayName}</div>}
          </div>

          <div>
            <label htmlFor="signupUsername" className="form-label small fw-semibold">Username</label>
            <input
              id="signupUsername"
              type="text"
              className={`form-control ${fieldErrors.username ? 'is-invalid' : ''}`}
              placeholder="e.g. rohan_cricket"
              value={form.username}
              onChange={handleChange('username')}
            />
            {fieldErrors.username && <div className="invalid-feedback">{fieldErrors.username}</div>}
          </div>

          <div>
            <label htmlFor="signupEmail" className="form-label small fw-semibold">Email address</label>
            <input
              id="signupEmail"
              type="email"
              className={`form-control ${fieldErrors.email ? 'is-invalid' : ''}`}
              placeholder="you@example.com"
              value={form.email}
              onChange={handleChange('email')}
            />
            {fieldErrors.email && <div className="invalid-feedback">{fieldErrors.email}</div>}
          </div>

          <div>
            <label htmlFor="signupPassword" className="form-label small fw-semibold">Password</label>
            <input
              id="signupPassword"
              type="password"
              className={`form-control ${fieldErrors.password ? 'is-invalid' : ''}`}
              placeholder="Minimum 6 characters"
              value={form.password}
              onChange={handleChange('password')}
            />
            {fieldErrors.password && <div className="invalid-feedback">{fieldErrors.password}</div>}
          </div>

          <button
            type="submit"
            className="btn btn-kb-green py-2 d-inline-flex align-items-center justify-content-center gap-2 mt-1"
            disabled={submitting}
          >
            <UserPlus size={17} />
            {submitting ? 'Creating account…' : 'Create Account'}
          </button>
        </form>

        <p className="text-center small text-muted mt-4 mb-0">
          Already have an account?{' '}
          <Link to="/login" className="fw-semibold text-decoration-none" style={{ color: '#00A86B' }}>
            Sign in
          </Link>
        </p>
      </div>
    </div>
  );
}
