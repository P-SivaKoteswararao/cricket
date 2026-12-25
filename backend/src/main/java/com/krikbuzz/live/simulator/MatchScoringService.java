package com.krikbuzz.live.simulator;

import com.krikbuzz.live.ball.BallEvent;
import com.krikbuzz.live.ball.BallEventRepository;
import com.krikbuzz.live.ball.ExtraType;
import com.krikbuzz.live.ball.WicketType;
import com.krikbuzz.live.match.*;
import com.krikbuzz.live.simulator.BallOutcomeGenerator.BallOutcome;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class MatchScoringService {

    public record ScoringResult(
            Match match,
            BallEvent ballEvent,
            boolean overStarted,
            boolean overCompleted,
            int completedOverNumber,
            int completedOverRuns
    ) {}

    private final MatchRepository matchRepository;
    private final BattingStatRepository battingStatRepository;
    private final BowlingStatRepository bowlingStatRepository;
    private final BallEventRepository ballEventRepository;

    public MatchScoringService(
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

    @Transactional
    public void initializeInnings(Match match, int inningsNumber) {
        match.setCurrentInnings(inningsNumber);
        match.setCurrentOverRuns(0);
        match.setCurrentOverLegalBalls(0);
        match.setPartnershipRuns(0);
        match.setPartnershipBalls(0);

        List<String> batters = TeamRoster.battersFor(match.getId(), inningsNumber);
        List<String> bowlers = TeamRoster.bowlersFor(match.getId(), inningsNumber);

        BattingStat opener1 = ensureBatter(match, inningsNumber, batters.get(0), 1);
        BattingStat opener2 = ensureBatter(match, inningsNumber, batters.get(1), 2);
        opener1.setCurrentlyBatting(true);
        opener2.setCurrentlyBatting(true);
        battingStatRepository.save(opener1);
        battingStatRepository.save(opener2);

        BowlingStat firstBowler = ensureBowler(match, inningsNumber, bowlers.get(0), 1);
        bowlingStatRepository.save(firstBowler);

        match.setStrikerName(opener1.getPlayerName());
        match.setNonStrikerName(opener2.getPlayerName());
        match.setCurrentBowlerName(firstBowler.getBowlerName());
        match.setStatus(MatchStatus.LIVE);
        match.setUpdatedAt(Instant.now());
        matchRepository.save(match);
    }

    @Transactional
    public ScoringResult applyBall(String matchId, BallOutcome outcome) {
        Match match = matchRepository.findById(matchId).orElseThrow();

        // If match was completed or in break, transition appropriately
        if (match.getStatus() == MatchStatus.INNINGS_BREAK) {
            initializeInnings(match, 2);
            match.setStatusText(match.getTeamBName() + " need " + (match.getInnings1Runs() + 1)
                    + " runs in " + match.getOversPerInnings() + " overs");
        } else if (match.getStatus() == MatchStatus.COMPLETED) {
            startNewDemoCycle(match);
        }

        int inn = match.getCurrentInnings();
        int cycle = match.getCycleNumber();
        int legalBallsBefore = match.getActiveLegalBalls();
        int overNumber = legalBallsBefore / 6;
        int overBallsBefore = match.getCurrentOverLegalBalls();
        boolean isFirstBallOfOver = (overBallsBefore == 0);

        // Ensure current batters & bowler exist
        List<String> batterRoster = TeamRoster.battersFor(matchId, inn);
        List<String> bowlerRoster = TeamRoster.bowlersFor(matchId, inn);

        if (match.getStrikerName() == null || match.getNonStrikerName() == null || match.getCurrentBowlerName() == null) {
            initializeInnings(match, inn);
        }

        String strikerName = match.getStrikerName();
        String nonStrikerName = match.getNonStrikerName();
        String bowlerName = match.getCurrentBowlerName();

        BattingStat striker = ensureBatter(match, inn, strikerName, batterRoster.indexOf(strikerName) + 1);
        BowlingStat bowler = ensureBowler(match, inn, bowlerName, bowlerRoster.indexOf(bowlerName) + 1);

        // Compute runs and balls
        int totalRuns = outcome.totalRuns();
        int runsOffBat = outcome.runsOffBat();
        int extraRuns = outcome.extraRuns();
        boolean legal = outcome.legalDelivery();

        // Update Match innings score
        if (inn == 1) {
            match.setInnings1Runs(match.getInnings1Runs() + totalRuns);
            if (legal) match.setInnings1LegalBalls(match.getInnings1LegalBalls() + 1);
            if (outcome.wicket()) match.setInnings1Wickets(match.getInnings1Wickets() + 1);
        } else {
            match.setInnings2Runs(match.getInnings2Runs() + totalRuns);
            if (legal) match.setInnings2LegalBalls(match.getInnings2LegalBalls() + 1);
            if (outcome.wicket()) match.setInnings2Wickets(match.getInnings2Wickets() + 1);
        }

        match.setExtrasTotal(match.getExtrasTotal() + extraRuns);
        if (runsOffBat == 4) match.setTotalFours(match.getTotalFours() + 1);
        if (runsOffBat == 6) match.setTotalSixes(match.getTotalSixes() + 1);

        int newOverRuns = match.getCurrentOverRuns() + totalRuns;
        int newOverLegalBalls = match.getCurrentOverLegalBalls() + (legal ? 1 : 0);
        match.setCurrentOverRuns(newOverRuns);
        match.setCurrentOverLegalBalls(newOverLegalBalls);

        // Update Batter stats
        if (outcome.extraType() != ExtraType.WIDE) {
            striker.setBalls(striker.getBalls() + 1);
        }
        striker.setRuns(striker.getRuns() + runsOffBat);
        if (runsOffBat == 4) striker.setFours(striker.getFours() + 1);
        if (runsOffBat == 6) striker.setSixes(striker.getSixes() + 1);

        // Update Bowler stats
        if (legal) {
            bowler.setLegalBalls(bowler.getLegalBalls() + 1);
        }
        if (outcome.extraType() == ExtraType.WIDE) {
            bowler.setWides(bowler.getWides() + 1);
            bowler.setRunsConceded(bowler.getRunsConceded() + extraRuns);
            bowler.setCurrentOverRuns(bowler.getCurrentOverRuns() + extraRuns);
        } else if (outcome.extraType() == ExtraType.NO_BALL) {
            bowler.setNoBalls(bowler.getNoBalls() + 1);
            bowler.setRunsConceded(bowler.getRunsConceded() + totalRuns);
            bowler.setCurrentOverRuns(bowler.getCurrentOverRuns() + totalRuns);
        } else if (outcome.extraType() == ExtraType.BYE || outcome.extraType() == ExtraType.LEG_BYE) {
            // Byes and leg-byes are not charged to the bowler
        } else {
            bowler.setRunsConceded(bowler.getRunsConceded() + runsOffBat);
            bowler.setCurrentOverRuns(bowler.getCurrentOverRuns() + runsOffBat);
        }

        // Partnership
        match.setPartnershipRuns(match.getPartnershipRuns() + totalRuns);
        if (outcome.extraType() != ExtraType.WIDE) {
            match.setPartnershipBalls(match.getPartnershipBalls() + 1);
        }

        String dismissedPlayer = null;
        if (outcome.wicket()) {
            dismissedPlayer = strikerName;
            striker.setOut(true);
            striker.setCurrentlyBatting(false);
            striker.setDismissalText(formatDismissal(outcome.wicketType(), bowlerName));
            if (outcome.wicketType() != WicketType.RUN_OUT) {
                bowler.setWickets(bowler.getWickets() + 1);
            }
            match.setPartnershipRuns(0);
            match.setPartnershipBalls(0);
        }

        battingStatRepository.save(striker);

        // Create BallEvent snapshot
        long nextSeq = match.getLastSeq() + 1;
        match.setLastSeq(nextSeq);

        int ballInOverDisplay = Math.min(6, Math.max(1, newOverLegalBalls));
        if (!legal && newOverLegalBalls == 0) {
            ballInOverDisplay = 1;
        }
        String badge = formatBadge(outcome);
        int activeScore = match.getActiveRuns();
        int activeWickets = match.getActiveWickets();
        int activeLegalBalls = match.getActiveLegalBalls();
        String oversDisplay = Match.formatOvers(activeLegalBalls);
        double runRate = Match.computeRunRate(activeScore, activeLegalBalls);

        boolean overCompleted = (legal && newOverLegalBalls == 6);
        int maxLegalBalls = match.getOversPerInnings() * 6;
        boolean targetChased = (inn == 2 && match.getInnings2Runs() > match.getInnings1Runs());
        boolean inningsCompleted = (activeWickets >= 10 || activeLegalBalls >= maxLegalBalls || targetChased);

        BallEvent ball = new BallEvent();
        ball.setMatchId(matchId);
        ball.setSeq(nextSeq);
        ball.setCycleNumber(cycle);
        ball.setInningsNumber(inn);
        ball.setOverNumber(overNumber);
        ball.setBallInOver(ballInOverDisplay);
        ball.setLegalDelivery(legal);
        ball.setRunsOffBat(runsOffBat);
        ball.setExtraRuns(extraRuns);
        ball.setTotalRuns(totalRuns);
        ball.setExtraType(outcome.extraType());
        ball.setWicket(outcome.wicket());
        ball.setWicketType(outcome.wicketType());
        ball.setDismissedPlayer(dismissedPlayer);
        ball.setBatterName(strikerName);
        ball.setNonStrikerName(nonStrikerName);
        ball.setBowlerName(bowlerName);
        ball.setBadge(badge);
        ball.setCommentaryText(buildBaseCommentary(bowlerName, strikerName, outcome, oversDisplay));
        ball.setCommentaryStatus("PENDING");
        ball.setTeamScore(activeScore);
        ball.setTeamWickets(activeWickets);
        ball.setOversDisplay(oversDisplay);
        ball.setRunRate(runRate);
        ball.setOverCompleted(overCompleted || inningsCompleted);
        ball.setInningsCompleted(inningsCompleted);
        ball.setEventTimestamp(Instant.now());

        ballEventRepository.save(ball);

        // Next batter after wicket
        if (outcome.wicket() && !inningsCompleted && activeWickets < 10) {
            int nextIndex = activeWickets + 1;
            if (nextIndex < batterRoster.size()) {
                BattingStat nextBatter = ensureBatter(match, inn, batterRoster.get(nextIndex), nextIndex + 1);
                nextBatter.setCurrentlyBatting(true);
                battingStatRepository.save(nextBatter);
                match.setStrikerName(nextBatter.getPlayerName());
            }
        } else if (!inningsCompleted) {
            // Rotate strike on odd runs
            int runsForRotation = (outcome.extraType() == ExtraType.BYE || outcome.extraType() == ExtraType.LEG_BYE)
                    ? extraRuns : runsOffBat;
            if (runsForRotation % 2 == 1) {
                swapStrike(match);
            }
        }

        // End of over handling
        if (overCompleted && !inningsCompleted) {
            if (bowler.getCurrentOverRuns() == 0) {
                bowler.setMaidens(bowler.getMaidens() + 1);
            }
            bowler.setCurrentOverRuns(0);
            swapStrike(match);

            // Switch bowler
            int nextOverIdx = (overNumber + 1) % bowlerRoster.size();
            String nextBowlerName = bowlerRoster.get(nextOverIdx);
            ensureBowler(match, inn, nextBowlerName, nextOverIdx + 1);
            match.setCurrentBowlerName(nextBowlerName);
            match.setCurrentOverRuns(0);
            match.setCurrentOverLegalBalls(0);
        }

        bowlingStatRepository.save(bowler);

        // Innings / Match transitions
        if (inningsCompleted) {
            if (inn == 1) {
                match.setStatus(MatchStatus.INNINGS_BREAK);
                match.setStatusText("Innings break · " + match.getTeamBName() + " need "
                        + (match.getInnings1Runs() + 1) + " to win");
            } else {
                match.setStatus(MatchStatus.COMPLETED);
                if (match.getInnings2Runs() > match.getInnings1Runs()) {
                    int wktsLeft = Math.max(0, 10 - match.getInnings2Wickets());
                    match.setStatusText(match.getTeamBName() + " won by " + wktsLeft + " wickets");
                } else if (match.getInnings1Runs() > match.getInnings2Runs()) {
                    int margin = match.getInnings1Runs() - match.getInnings2Runs();
                    match.setStatusText(match.getTeamAName() + " won by " + margin + " runs");
                } else {
                    match.setStatusText("Match tied! Super thrilling finish");
                }
            }
        } else {
            if (inn == 1) {
                match.setStatusText(match.getTeamAShortName() + " batting · Live from " + match.getVenue());
            } else {
                int needed = Math.max(0, (match.getInnings1Runs() + 1) - match.getInnings2Runs());
                int ballsLeft = Math.max(0, maxLegalBalls - match.getInnings2LegalBalls());
                match.setStatusText(match.getTeamBShortName() + " need " + needed + " off " + ballsLeft + " balls");
            }
        }

        match.setUpdatedAt(Instant.now());
        matchRepository.save(match);

        return new ScoringResult(
                match,
                ball,
                isFirstBallOfOver,
                overCompleted || inningsCompleted,
                overNumber,
                newOverRuns
        );
    }

    @Transactional
    public Match startNewDemoCycle(Match match) {
        int nextCycle = match.getCycleNumber() + 1;
        match.setCycleNumber(nextCycle);
        match.setInnings1Runs(0);
        match.setInnings1Wickets(0);
        match.setInnings1LegalBalls(0);
        match.setInnings2Runs(0);
        match.setInnings2Wickets(0);
        match.setInnings2LegalBalls(0);
        match.setTotalFours(0);
        match.setTotalSixes(0);
        match.setExtrasTotal(0);
        match.setCurrentOverRuns(0);
        match.setCurrentOverLegalBalls(0);
        match.setPartnershipRuns(0);
        match.setPartnershipBalls(0);
        match.setStatus(MatchStatus.LIVE);
        match.setStatusText("New live simulation cycle started · " + match.getTeamAShortName() + " batting first");
        initializeInnings(match, 1);
        return matchRepository.save(match);
    }

    private BattingStat ensureBatter(Match match, int innings, String playerName, int order) {
        return battingStatRepository
                .findByMatchIdAndCycleNumberAndInningsNumberAndPlayerName(
                        match.getId(), match.getCycleNumber(), innings, playerName
                )
                .orElseGet(() -> battingStatRepository.save(
                        new BattingStat(match.getId(), match.getCycleNumber(), innings, playerName, Math.max(1, order))
                ));
    }

    private BowlingStat ensureBowler(Match match, int innings, String bowlerName, int order) {
        return bowlingStatRepository
                .findByMatchIdAndCycleNumberAndInningsNumberAndBowlerName(
                        match.getId(), match.getCycleNumber(), innings, bowlerName
                )
                .orElseGet(() -> bowlingStatRepository.save(
                        new BowlingStat(match.getId(), match.getCycleNumber(), innings, bowlerName, Math.max(1, order))
                ));
    }

    private void swapStrike(Match match) {
        String temp = match.getStrikerName();
        match.setStrikerName(match.getNonStrikerName());
        match.setNonStrikerName(temp);
    }

    private String formatBadge(BallOutcome o) {
        if (o.wicket()) return "W";
        if (o.extraType() == ExtraType.WIDE) return "WD";
        if (o.extraType() == ExtraType.NO_BALL) return o.runsOffBat() > 0 ? "NB+" + o.runsOffBat() : "NB";
        if (o.extraType() == ExtraType.BYE) return o.extraRuns() + "B";
        if (o.extraType() == ExtraType.LEG_BYE) return o.extraRuns() + "LB";
        return String.valueOf(o.runsOffBat());
    }

    private String formatDismissal(WicketType type, String bowlerName) {
        return switch (type) {
            case BOWLED -> "b " + bowlerName;
            case CAUGHT -> "c deep mid-wicket b " + bowlerName;
            case LBW -> "lbw b " + bowlerName;
            case STUMPED -> "st keeper b " + bowlerName;
            case RUN_OUT -> "run out (direct hit)";
            default -> "out b " + bowlerName;
        };
    }

    private String buildBaseCommentary(String bowler, String batter, BallOutcome o, String oversDisplay) {
        if (o.wicket()) {
            return String.format("%s: WICKET! %s removes %s (%s). Huge breakthrough for the bowling side!",
                    oversDisplay, bowler, batter, o.wicketType().name().toLowerCase().replace('_', ' '));
        }
        if (o.extraType() == ExtraType.WIDE) {
            return String.format("%s: %s to %s, WIDE down the leg side. Extra run added.", oversDisplay, bowler, batter);
        }
        if (o.extraType() == ExtraType.NO_BALL) {
            return String.format("%s: %s oversteps! NO BALL to %s, %d run(s) off the bat plus extra.",
                    oversDisplay, bowler, batter, o.runsOffBat());
        }
        if (o.extraType() == ExtraType.LEG_BYE || o.extraType() == ExtraType.BYE) {
            return String.format("%s: %s to %s, %d leg bye stolen.", oversDisplay, bowler, batter, o.extraRuns());
        }
        return switch (o.runsOffBat()) {
            case 6 -> String.format("%s: SIX! %s launches %s high over long-on for a massive maximum!", oversDisplay, batter, bowler);
            case 4 -> String.format("%s: FOUR! %s drives %s crisply through the covers to the rope!", oversDisplay, batter, bowler);
            case 3 -> String.format("%s: %s places %s into the gap and they race back for THREE.", oversDisplay, batter, bowler);
            case 2 -> String.format("%s: %s tucks %s behind square and steals a sharp couple.", oversDisplay, batter, bowler);
            case 1 -> String.format("%s: %s rotates strike with a neat single off %s.", oversDisplay, batter, bowler);
            default -> String.format("%s: DOT ball. Tight line from %s to %s, defended back.", oversDisplay, bowler, batter);
        };
    }
}
