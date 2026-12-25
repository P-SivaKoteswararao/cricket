import { Navigate, Link } from 'react-router-dom';
import { ShieldAlert } from 'lucide-react';
import { useAuth } from '../context/AuthContext';

export default function AdminRoute({ children }) {
  const { isAuthenticated, isAdmin, loading } = useAuth();

  if (loading) {
    return (
      <div className="container py-5 text-center text-muted">
        <div className="spinner-border text-success mb-2" role="status" />
        <div>Verifying access…</div>
      </div>
    );
  }

  if (!isAuthenticated) {
    return <Navigate to="/login" replace />;
  }

  if (!isAdmin) {
    return (
      <div className="container py-5">
        <div className="kb-card p-5 text-center mx-auto" style={{ maxWidth: 480 }}>
          <ShieldAlert size={44} className="text-danger mb-3" />
          <h3 className="fw-bold mb-2">Admin Access Required</h3>
          <p className="text-muted mb-4">
            This dashboard is restricted to administrators managing live match simulations.
          </p>
          <Link to="/" className="btn btn-kb-navy px-4">
            Back to Home
          </Link>
        </div>
      </div>
    );
  }

  return children;
}
