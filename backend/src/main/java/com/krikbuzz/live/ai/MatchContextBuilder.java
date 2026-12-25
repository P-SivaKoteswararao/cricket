package com.krikbuzz.live.ai;

import com.krikbuzz.live.ball.BallEvent;
import com.krikbuzz.live.ball.BallEventRepository;
import com.krikbuzz.live.exception.ResourceNotFoundException;
import com.krikbuzz.live.match.*;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Component
public class MatchContextBuilder {

    private final MatchRepository matchRepository;
    private final BattingStatRepository battingStatRepository;
    private final BowlingStatRepository bowlingStatRepository;
    private final BallEventRepository ballEventRepository;

    public MatchContextBuilder(
            MatchRepository matchRepository,
            BattingStatRepository battingStatRepository,
            BowlingStatRepository bowlingStatRepository,
            BallEventRepository ballEventRepository
    ) {
        this.matchRepository = matchRepository;
        this.battingStatRepository = battingStatRepository;
        this.bowlingStatRepository = bowlingStatRepository;
        this.ballEventRepository = ballEventRepository;
    }

    @Transactional(readOnly = true)
    public MatchContextSnapshot buildSnapshot(String matchId) {
        Match m = matchRepository.findById(matchId)
                .orElseThrow(() -> new ResourceNotFoundException("Match not found: " + matchId));

        int inn = m.getCurrentInnings();
        int cycle = m.getCycleNumber();

        List<BattingStat> batterEntities = battingStatRepository
                .findByMatchIdAndCycleNumberAndInningsNumberOrderByBattingOrderAsc(matchId, cycle, inn);
        List<BowlingStat> bowlerEntities = bowlingStatRepository
                .findByMatchIdAndCycleNumberAndInningsNumberOrderByBowlingOrderAsc(matchId, cycle, inn);

        List<MatchContextSnapshot.BatterSnapshot> batters = batterEntities.stream()
                .map(b -> new MatchContextSnapshot.BatterSnapshot(
                        b.getPlayerName(), b.getRuns(), b.getBalls(), b.getFours(), b.getSixes(),
                        b.getStrikeRate(), b.isOut(), b.isCurrentlyBatting()
                ))
                .toList();

        List<MatchContextSnapshot.BowlerSnapshot> bowlers = bowlerEntities.stream()
                .map(b -> new MatchContextSnapshot.BowlerSnapshot(
                        b.getBowlerName(), b.getOversDisplay(), b.getRunsConceded(), b.getWickets(), b.getEconomy()
                ))
                .toList();

        MatchContextSnapshot.BatterSnapshot topScorer = batters.stream()
                .max(Comparator.comparingInt(MatchContextSnapshot.BatterSnapshot::runs)
                        .thenComparing(b -> -b.balls()))
                .orElse(null);

        MatchContextSnapshot.BowlerSnapshot topBowler = bowlers.stream()
                .max(Comparator.comparingInt(MatchContextSnapshot.BowlerSnapshot::wickets)
                        .thenComparingDouble(b -> -b.economy()))
                .orElse(null);

        int activeLegalBalls = m.getActiveLegalBalls();
        int currentOverNum = activeLegalBalls / 6;
        int prevOverNum = m.getCurrentOverLegalBalls() == 0 && currentOverNum > 0
                ? currentOverNum - 1
                : currentOverNum - 1;

        MatchContextSnapshot.OverSnapshot prevOver = prevOverNum >= 0
                ? buildOverSnapshot(matchId, cycle, inn, prevOverNum)
                : null;
        MatchContextSnapshot.OverSnapshot currOver = buildOverSnapshot(matchId, cycle, inn, currentOverNum);

        List<BallEvent> recent = ballEventRepository.findByMatchIdOrderBySeqDesc(matchId, PageRequest.of(0, 12));
        List<String> recentBadges = recent.stream()
                .sorted(Comparator.comparingLong(BallEvent::getSeq))
                .map(BallEvent::getBadge)
                .toList();

        Integer target = inn == 2 ? m.getInnings1Runs() + 1 : null;
        Double rrr = null;
        if (target != null) {
            int ballsRemaining = (m.getOversPerInnings() * 6) - m.getInnings2LegalBalls();
            int needed = Math.max(0, target - m.getInnings2Runs());
            if (ballsRemaining > 0 && needed > 0) {
                rrr = Math.round((needed / (ballsRemaining / 6.0)) * 100.0) / 100.0;
            }
        }

        return new MatchContextSnapshot(
                m.getId(),
                m.getTitle(),
                m.getStatus().name(),
                m.getStatusText(),
                m.getActiveBattingTeamName(),
                m.getActiveBowlingTeamName(),
                inn,
                m.getActiveRuns(),
                m.getActiveWickets(),
                Match.formatOvers(activeLegalBalls),
                Match.computeRunRate(m.getActiveRuns(), activeLegalBalls),
                target,
                rrr,
                m.getTotalFours(),
                m.getTotalSixes(),
                m.getExtrasTotal(),
                m.getStrikerName(),
                m.getNonStrikerName(),
                m.getCurrentBowlerName(),
                m.getPartnershipRuns(),
                m.getPartnershipBalls(),
                topScorer,
                topBowler,
                prevOver,
                currOver,
                batters,
                bowlers,
                recentBadges,
                m.getInnings1Runs(),
                m.getInnings1Wickets(),
                Match.formatOvers(m.getInnings1LegalBalls()),
                m.getTeamAName(),
                m.getTeamBName()
        );
    }

    private MatchContextSnapshot.OverSnapshot buildOverSnapshot(String matchId, int cycle, int inn, int overNum) {
        List<BallEvent> balls = ballEventRepository
                .findByMatchIdAndCycleNumberAndInningsNumberAndOverNumberOrderBySeqAsc(matchId, cycle, inn, overNum);
        if (balls.isEmpty()) return null;
        int runs = balls.stream().mapToInt(BallEvent::getTotalRuns).sum();
        int wickets = (int) balls.stream().filter(BallEvent::isWicket).count();
        String bowler = balls.get(balls.size() - 1).getBowlerName();
        return new MatchContextSnapshot.OverSnapshot(
                overNum + 1,
                runs,
                wickets,
                bowler,
                balls.stream().map(BallEvent::getBadge).toList()
        );
    }
}
