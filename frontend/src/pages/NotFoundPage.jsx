import { Link } from 'react-router-dom';

export default function NotFoundPage() {
  return (
    <div className="container py-5 text-center">
      <div className="kb-card p-5 mx-auto" style={{ maxWidth: 460 }}>
        <div className="display-4 fw-bold mb-2" style={{ color: '#101B35' }}>404</div>
        <h2 className="h5 fw-bold mb-2">Page Not Found</h2>
        <p className="text-muted small mb-4">
          That delivery went way outside off stump. Let&apos;s head back to the live matches!
        </p>
        <Link to="/" className="btn btn-kb-green px-4">
          Go Home
        </Link>
      </div>
    </div>
  );
}
