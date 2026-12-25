import { Link } from 'react-router-dom';
import { DEMO_MATCH_ID } from '../../constants/config';

export default function Footer() {
  return (
    <footer className="kb-footer py-4 mt-5">
      <div className="container d-flex flex-column flex-md-row align-items-center justify-content-between gap-2 small">
        <div className="d-flex align-items-center gap-2">
          <span className="kb-brand-mark" style={{ width: 26, height: 26, fontSize: '0.7rem' }}>KB</span>
          <span>
            <strong className="text-white">Krikbuzz Live</strong> — Real-time cricket scores, predictions & AI match analysis.
          </span>
        </div>
        <div className="d-flex gap-3">
          <Link to={`/matches/${DEMO_MATCH_ID}`} className="text-decoration-none text-white-50">
            Live Match
          </Link>
          <Link to="/predictions" className="text-decoration-none text-white-50">
            Predictions
          </Link>
          <Link to="/leaderboard" className="text-decoration-none text-white-50">
            Leaderboard
          </Link>
        </div>
      </div>
    </footer>
  );
}
