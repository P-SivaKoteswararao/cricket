import { ClipboardList } from 'lucide-react';
import { EmptyState } from '../common/CommonUi';

export default function ScorecardView({ scorecards = [] }) {
  if (!scorecards.length) {
    return (
      <div className="kb-card p-3">
        <EmptyState
          icon={ClipboardList}
          title="Scorecard unavailable"
          description="Batting and bowling stats will populate once the match begins."
        />
      </div>
    );
  }

  return (
    <div className="d-flex flex-column gap-4">
      {scorecards.map((inn) => (
        <div key={inn.inningsNumber} className="kb-card overflow-hidden">
          <div className="p-3 d-flex flex-wrap align-items-center justify-content-between gap-2 text-white" style={{ backgroundColor: '#101B35' }}>
            <div>
              <span className="fw-bold">{inn.battingTeamName}</span>
              <span className="text-white-50 small ms-2">Innings {inn.inningsNumber}</span>
            </div>
            <div className="fw-bold tabular-nums">
              {inn.runs}/{inn.wickets}
              <span className="text-white-50 fw-normal small ms-2">
                ({inn.overs} ov · CRR {Number(inn.runRate).toFixed(2)})
              </span>
            </div>
          </div>

          <div className="p-3">
            <h6 className="small text-uppercase fw-bold text-muted mb-2">Batting</h6>
            <div className="table-responsive mb-4">
              <table className="table table-sm table-hover align-middle mb-0">
                <thead className="table-light small">
                  <tr>
                    <th>Batter</th>
                    <th>Dismissal</th>
                    <th className="text-end">R</th>
                    <th className="text-end">B</th>
                    <th className="text-end">4s</th>
                    <th className="text-end">6s</th>
                    <th className="text-end">SR</th>
                  </tr>
                </thead>
                <tbody className="tabular-nums small">
                  {inn.batters.map((b) => (
                    <tr key={b.playerName}>
                      <td className="fw-semibold">
                        {b.playerName}
                        {b.currentlyBatting && <span className="text-success ms-1">*</span>}
                      </td>
                      <td className="text-muted">
                        {b.out ? b.dismissalText : b.currentlyBatting ? 'batting' : 'not out'}
                      </td>
                      <td className="text-end fw-bold">{b.runs}</td>
                      <td className="text-end">{b.balls}</td>
                      <td className="text-end">{b.fours}</td>
                      <td className="text-end">{b.sixes}</td>
                      <td className="text-end">{Number(b.strikeRate).toFixed(1)}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>

            <h6 className="small text-uppercase fw-bold text-muted mb-2">Bowling</h6>
            <div className="table-responsive">
              <table className="table table-sm table-hover align-middle mb-0">
                <thead className="table-light small">
                  <tr>
                    <th>Bowler</th>
                    <th className="text-end">O</th>
                    <th className="text-end">M</th>
                    <th className="text-end">R</th>
                    <th className="text-end">W</th>
                    <th className="text-end">ECON</th>
                    <th className="text-end">WD</th>
                    <th className="text-end">NB</th>
                  </tr>
                </thead>
                <tbody className="tabular-nums small">
                  {inn.bowlers.map((bw) => (
                    <tr key={bw.bowlerName}>
                      <td className="fw-semibold">{bw.bowlerName}</td>
                      <td className="text-end">{bw.overs}</td>
                      <td className="text-end">{bw.maidens}</td>
                      <td className="text-end">{bw.runsConceded}</td>
                      <td className="text-end fw-bold text-danger">{bw.wickets}</td>
                      <td className="text-end">{Number(bw.economy).toFixed(2)}</td>
                      <td className="text-end text-muted">{bw.wides}</td>
                      <td className="text-end text-muted">{bw.noBalls}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        </div>
      ))}
    </div>
  );
}
