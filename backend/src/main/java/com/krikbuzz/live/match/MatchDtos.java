package com.krikbuzz.live.match;

import com.krikbuzz.live.ball.BallEventDto;

import java.time.Instant;
import java.util.List;

public final class MatchDtos {

    private MatchDtos() {}

    public record BattingRowDto(
            String playerName,
            int battingOrder,
            int runs,
            int balls,
            int fours,
            int sixes,
            double strikeRate,
            boolean out,
            boolean currentlyBatting,
            String dismissalText
    ) {
        public static BattingRowDto from(BattingStat s) {
            return new BattingRowDto(
                    s.getPlayerName(),
                    s.getBattingOrder(),
                    s.getRuns(),
                    s.getBalls(),
                    s.getFours(),
                    s.getSixes(),
                    s.getStrikeRate(),
                    s.isOut(),
                    s.isCurrentlyBatting(),
                    s.getDismissalText()
            );
        }
    }

    public record BowlingRowDto(
            String bowlerName,
            int bowlingOrder,
            String overs,
            int legalBalls,
            int maidens,
            int runsConceded,
            int wickets,
            double economy,
            int wides,
            int noBalls
    ) {
        public static BowlingRowDto from(BowlingStat s) {
            return new BowlingRowDto(
                    s.getBowlerName(),
                    s.getBowlingOrder(),
                    s.getOversDisplay(),
                    s.getLegalBalls(),
                    s.getMaidens(),
                    s.getRunsConceded(),
                    s.getWickets(),
                    s.getEconomy(),
                    s.getWides(),
                    s.getNoBalls()
            );
        }
    }

    public record InningsScorecardDto(
            int inningsNumber,
            String battingTeamName,
            String battingTeamShort,
            String bowlingTeamName,
            String bowlingTeamShort,
            int runs,
            int wickets,
            String overs,
            double runRate,
            List<BattingRowDto> batters,
            List<BowlingRowDto> bowlers
    ) {}

    public record OverSummaryDto(
            int inningsNumber,
            int overNumber, // 0-indexed
            int displayOver, // 1-indexed
            int runs,
            int wickets,
            String bowlerName,
            List<String> balls,
            int scoreAtEnd,
            int wicketsAtEnd
    ) {}

    public record MatchSummaryDto(
            String id,
            String title,
            String seriesName,
            String venue,
            MatchFormat format,
            MatchStatus status,
            int oversPerInnings,
            boolean featured,
            boolean simulationEnabled,
            String teamAName,
            String teamAShortName,
            String teamAColor,
            String teamBName,
            String teamBShortName,
            String teamBColor,
            int innings1Runs,
            int innings1Wickets,
            String innings1Overs,
            int innings2Runs,
            int innings2Wickets,
            String innings2Overs,
            int currentInnings,
            int cycleNumber,
            double currentRunRate,
            Double requiredRunRate,
            Integer target,
            long lastSeq,
            String statusText,
            String tossSummary,
            Instant scheduledAt,
            Instant updatedAt
    ) {
        public static MatchSummaryDto from(Match m) {
            double crr = Match.computeRunRate(m.getActiveRuns(), m.getActiveLegalBalls());
            Integer target = m.getCurrentInnings() == 2 ? m.getInnings1Runs() + 1 : null;
            Double rrr = null;
            if (target != null) {
                int ballsRemaining = (m.getOversPerInnings() * 6) - m.getInnings2LegalBalls();
                int runsNeeded = Math.max(0, target - m.getInnings2Runs());
                if (ballsRemaining > 0 && runsNeeded > 0) {
                    rrr = Math.round((runsNeeded / (ballsRemaining / 6.0)) * 100.0) / 100.0;
                } else {
                    rrr = 0.0;
                }
            }
            return new MatchSummaryDto(
                    m.getId(),
                    m.getTitle(),
                    m.getSeriesName(),
                    m.getVenue(),
                    m.getFormat(),
                    m.getStatus(),
                    m.getOversPerInnings(),
                    m.isFeatured(),
                    m.isSimulationEnabled(),
                    m.getTeamAName(),
                    m.getTeamAShortName(),
                    m.getTeamAColor(),
                    m.getTeamBName(),
                    m.getTeamBShortName(),
                    m.getTeamBColor(),
                    m.getInnings1Runs(),
                    m.getInnings1Wickets(),
                    Match.formatOvers(m.getInnings1LegalBalls()),
                    m.getInnings2Runs(),
                    m.getInnings2Wickets(),
                    Match.formatOvers(m.getInnings2LegalBalls()),
                    m.getCurrentInnings(),
                    m.getCycleNumber(),
                    crr,
                    rrr,
                    target,
                    m.getLastSeq(),
                    m.getStatusText(),
                    m.getTossSummary(),
                    m.getScheduledAt(),
                    m.getUpdatedAt()
            );
        }
    }

    public record MatchDetailDto(
            MatchSummaryDto match,
            BattingRowDto striker,
            BattingRowDto nonStriker,
            BowlingRowDto currentBowler,
            int partnershipRuns,
            int partnershipBalls,
            int totalFours,
            int totalSixes,
            int extrasTotal,
            int currentOverRuns,
            int currentOverLegalBalls,
            List<BallEventDto> recentBalls,
            List<OverSummaryDto> overSummaries,
            List<InningsScorecardDto> inningsScorecards
    ) {}
}
