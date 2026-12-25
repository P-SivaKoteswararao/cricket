import { Link } from 'react-router-dom';
import { ArrowRight, MapPin, Radio, Sparkles, Target } from 'lucide-react';
import { TeamCrest } from '../common/CommonUi';

export default function FeaturedMatchBanner({ match }) {
  if (!match) return null;

  const activeRuns = match.currentInnings === 1 ? match.innings1Runs : match.innings2Runs;
  const activeWickets = match.currentInnings === 1 ? match.innings1Wickets : match.innings2Wickets;
  const activeOvers = match.currentInnings === 1 ? match.innings1Overs : match.innings2Overs;
  const activeShort = match.currentInnings === 1 ? match.teamAShortName : match.teamBShortName;

  return (
    <section className="kb-hero-banner p-4 p-lg-5 mb-4">
      <div className="row align-items-center g-4 position-relative" style={{ zIndex: 1 }}>
        <div className="col-lg-7">
          <div className="d-flex flex-wrap align-items-center gap-2 mb-3">
            <span className="badge rounded-pill d-inline-flex align-items-center gap-2 px-3 py-2" style={{ backgroundColor: 'rgba(182,242,58,0.16)', color: '#B6F23A', fontSize: '0.75rem' }}>
              <span className="live-dot live-dot-lime" />
              FEATURED LIVE MATCH
            </span>
            <span className="badge rounded-pill px-3 py-2" style={{ backgroundColor: 'rgba(255,255,255,0.1)', fontSize: '0.75rem' }}>
              {match.format} · {match.oversPerInnings} Overs
            </span>
          </div>

          <h1 className="display-6 fw-extrabold mb-2" style={{ fontWeight: 800 }}>
            {match.title}
          </h1>
          <p className="text-white-50 mb-3 d-flex flex-wrap align-items-center gap-2 small">
            <span>{match.seriesName}</span>
            <span>·</span>
            <span className="d-inline-flex align-items-center gap-1">
              <MapPin size={14} />
              {match.venue}
            </span>
          </p>

          <div className="d-flex flex-wrap align-items-center gap-2 mt-3">
            <Link to={`/matches/${match.id}`} className="btn btn-kb-lime px-4 py-2 d-inline-flex align-items-center gap-2">
              <Radio size={17} />
              Open Live Match Centre
              <ArrowRight size={16} />
            </Link>
            <Link to="/predictions" className="btn btn-outline-light px-3 py-2 d-inline-flex align-items-center gap-2 rounded-3">
              <Target size={16} />
              Predict Next Over
            </Link>
          </div>
        </div>

        <div className="col-lg-5">
          <div className="p-3 p-sm-4 rounded-4" style={{ backgroundColor: 'rgba(255,255,255,0.07)', border: '1px solid rgba(255,255,255,0.12)' }}>
            <div className="d-flex align-items-center justify-content-between mb-3">
              <div className="d-flex align-items-center gap-2">
                <TeamCrest shortName={match.teamAShortName} color={match.teamAColor} size={42} />
                <span className="text-white-50 fw-semibold small">vs</span>
                <TeamCrest shortName={match.teamBShortName} color={match.teamBColor} size={42} />
              </div>
              <span className="small d-inline-flex align-items-center gap-1" style={{ color: '#B6F23A' }}>
                <Sparkles size={14} />
                AI Commentary
              </span>
            </div>

            <div className="d-flex align-items-baseline justify-content-between mb-2">
              <div>
                <div className="text-white-50 small fw-semibold">{activeShort} · Innings {match.currentInnings}</div>
                <div className="kb-score-big tabular-nums">
                  {activeRuns}/{activeWickets}
                </div>
              </div>
              <div className="text-end tabular-nums">
                <div className="fs-5 fw-bold">{activeOvers} ov</div>
                <div className="small" style={{ color: '#B6F23A' }}>
                  CRR {Number(match.currentRunRate || 0).toFixed(2)}
                </div>
              </div>
            </div>

            <div className="small text-white-50 pt-2 border-top border-white border-opacity-10">
              {match.statusText}
            </div>
          </div>
        </div>
      </div>
    </section>
  );
}
