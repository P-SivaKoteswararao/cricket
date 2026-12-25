import { Link, NavLink, useNavigate } from 'react-router-dom';
import { Radio, Trophy, Target, ShieldCheck, LogOut, User } from 'lucide-react';
import { useAuth } from '../../context/AuthContext';
import { DEMO_MATCH_ID } from '../../constants/config';

export default function Navbar() {
  const { user, isAuthenticated, isAdmin, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/');
  };

  return (
    <nav className="navbar navbar-expand-lg navbar-dark kb-navbar sticky-top">
      <div className="container">
        <Link className="navbar-brand d-flex align-items-center gap-2 fw-bold text-white" to="/">
          <span className="kb-brand-mark">KB</span>
          <span>
            Krikbuzz <span style={{ color: '#B6F23A' }}>Live</span>
          </span>
        </Link>

        <button
          className="navbar-toggler border-0"
          type="button"
          data-bs-toggle="collapse"
          data-bs-target="#kbNavContent"
          aria-controls="kbNavContent"
          aria-expanded="false"
          aria-label="Toggle navigation"
        >
          <span className="navbar-toggler-icon" />
        </button>

        <div className="collapse navbar-collapse" id="kbNavContent">
          <ul className="navbar-nav me-auto ms-lg-3 gap-1 mt-3 mt-lg-0">
            <li className="nav-item">
              <NavLink className="nav-link" to="/" end>
                Matches
              </NavLink>
            </li>
            <li className="nav-item">
              <NavLink className="nav-link d-inline-flex align-items-center gap-1" to={`/matches/${DEMO_MATCH_ID}`}>
                <Radio size={15} />
                Live Centre
              </NavLink>
            </li>
            <li className="nav-item">
              <NavLink className="nav-link d-inline-flex align-items-center gap-1" to="/predictions">
                <Target size={15} />
                Predictions
              </NavLink>
            </li>
            <li className="nav-item">
              <NavLink className="nav-link d-inline-flex align-items-center gap-1" to="/leaderboard">
                <Trophy size={15} />
                Leaderboard
              </NavLink>
            </li>
            {isAdmin && (
              <li className="nav-item">
                <NavLink className="nav-link d-inline-flex align-items-center gap-1" to="/admin">
                  <ShieldCheck size={15} />
                  Admin
                </NavLink>
              </li>
            )}
          </ul>

          <div className="d-flex align-items-center gap-2 mt-3 mt-lg-0">
            {isAuthenticated ? (
              <>
                <div className="d-flex align-items-center gap-2 px-3 py-1 rounded-3 text-white" style={{ backgroundColor: 'rgba(255,255,255,0.09)' }}>
                  <User size={15} style={{ color: '#B6F23A' }} />
                  <span className="small fw-semibold">{user.displayName}</span>
                  <span className="badge rounded-pill" style={{ backgroundColor: isAdmin ? '#B6F23A' : '#00A86B', color: isAdmin ? '#101B35' : '#fff', fontSize: '0.68rem' }}>
                    {user.role}
                  </span>
                </div>
                <button
                  type="button"
                  onClick={handleLogout}
                  className="btn btn-outline-light btn-sm d-inline-flex align-items-center gap-1 rounded-3"
                  aria-label="Log out"
                >
                  <LogOut size={14} />
                  <span className="d-lg-inline">Logout</span>
                </button>
              </>
            ) : (
              <>
                <Link to="/login" className="btn btn-outline-light btn-sm px-3 rounded-3">
                  Login
                </Link>
                <Link to="/signup" className="btn btn-kb-lime btn-sm px-3">
                  Sign Up
                </Link>
              </>
            )}
          </div>
        </div>
      </div>
    </nav>
  );
}
