package com.krikbuzz.live.prediction;

import com.krikbuzz.live.auth.AuthService;
import com.krikbuzz.live.exception.ConflictException;
import com.krikbuzz.live.exception.ResourceNotFoundException;
import com.krikbuzz.live.leaderboard.LeaderboardService;
import com.krikbuzz.live.match.Match;
import com.krikbuzz.live.match.MatchRepository;
import com.krikbuzz.live.match.MatchStatus;
import com.krikbuzz.live.prediction.PredictionDtos.PredictionDto;
import com.krikbuzz.live.prediction.PredictionDtos.SubmitPredictionRequest;
import com.krikbuzz.live.prediction.PredictionDtos.UpcomingOverContextDto;
import com.krikbuzz.live.simulator.MatchEvents.OverCompletedEvent;
import com.krikbuzz.live.simulator.MatchEvents.OverStartedEvent;
import com.krikbuzz.live.user.User;
import com.krikbuzz.live.user.UserRepository;
import com.krikbuzz.live.websocket.WebSocketSessionRegistry;
import com.krikbuzz.live.websocket.WsMessageDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class PredictionService {

    private static final Logger log = LoggerFactory.getLogger(PredictionService.class);

    private final PredictionRepository predictionRepository;
    private final MatchRepository matchRepository;
    private final UserRepository userRepository;
    private final AuthService authService;
    private final LeaderboardService leaderboardService;
    private final WebSocketSessionRegistry wsRegistry;

    public PredictionService(
            PredictionRepository predictionRepository,
            MatchRepository matchRepository,
            UserRepository userRepository,
            AuthService authService,
            LeaderboardService leaderboardService,
            WebSocketSessionRegistry wsRegistry
    ) {
        this.predictionRepository = predictionRepository;
        this.matchRepository = matchRepository;
        this.userRepository = userRepository;
        this.authService = authService;
        this.leaderboardService = leaderboardService;
        this.wsRegistry = wsRegistry;
    }

    @Transactional(readOnly = true)
    public UpcomingOverContextDto getUpcomingContext(String matchId, String userEmail) {
        Match match = matchRepository.findById(matchId)
                .orElseThrow(() -> new ResourceNotFoundException("Match not found: " + matchId));

        User user = userEmail != null ? authService.getUserEntity(userEmail) : null;
        int currentLegalBalls = match.getActiveLegalBalls();
        int currentOver = currentLegalBalls / 6;
        int ballsInCurrentOver = match.getCurrentOverLegalBalls();
        int targetOver = computeUpcomingTargetOver(match);
        boolean open = isOpenForPrediction(match, targetOver);
        String lockReason = open ? null : resolveLockReason(match);

        PredictionDto existing = null;
        List<PredictionDto> history = List.of();
        if (user != null) {
            existing = predictionRepository
                    .findByUserIdAndMatchIdAndCycleNumberAndInningsNumberAndTargetOver(
                            user.getId(), matchId, match.getCycleNumber(), match.getCurrentInnings(), targetOver
                    )
                    .map(PredictionDto::from)
                    .orElse(null);
            history = predictionRepository.findByUserIdAndMatchIdOrderByCreatedAtDesc(user.getId(), matchId)
                    .stream()
                    .limit(30)
                    .map(PredictionDto::from)
                    .toList();
        }

        return new UpcomingOverContextDto(
                matchId,
                match.getCycleNumber(),
                match.getCurrentInnings(),
                currentOver,
                targetOver,
                targetOver + 1,
                open,
                lockReason,
                Math.max(0, 6 - ballsInCurrentOver),
                existing,
                history
        );
    }

    @Transactional
    public PredictionDto submitPrediction(String matchId, String userEmail, SubmitPredictionRequest request) {
        Match match = matchRepository.findById(matchId)
                .orElseThrow(() -> new ResourceNotFoundException("Match not found: " + matchId));
        User user = authService.getUserEntity(userEmail);

        if (match.getStatus() != MatchStatus.LIVE) {
            throw new ConflictException(resolveLockReason(match));
        }

        int upcomingTarget = computeUpcomingTargetOver(match);
        int targetOver = request.targetOver() != null ? request.targetOver() : upcomingTarget;

        // Enforce strict locking once an over has started
        int currentLegalBalls = match.getActiveLegalBalls();
        int currentOver = currentLegalBalls / 6;
        boolean targetOverStarted = (targetOver < currentOver)
                || (targetOver == currentOver && match.getCurrentOverLegalBalls() > 0);
        if (targetOverStarted) {
            throw new ConflictException("Predictions are locked because over " + (targetOver + 1) + " has already started.");
        }
        if (targetOver >= match.getOversPerInnings()) {
            throw new ConflictException("No upcoming over available in this innings.");
        }
        if (targetOver != upcomingTarget) {
            throw new ConflictException("You can only predict for the upcoming over (Over " + (upcomingTarget + 1) + ").");
        }

        Optional<Prediction> existingOpt = predictionRepository
                .findByUserIdAndMatchIdAndCycleNumberAndInningsNumberAndTargetOver(
                        user.getId(), matchId, match.getCycleNumber(), match.getCurrentInnings(), targetOver
                );

        Prediction saved;
        if (existingOpt.isPresent()) {
            Prediction existing = existingOpt.get();
            if (existing.getStatus() != PredictionStatus.PENDING) {
                throw new ConflictException("Your prediction for over " + (targetOver + 1) + " is already locked.");
            }
            existing.setPredictedBucket(request.bucket());
            saved = predictionRepository.save(existing);
        } else {
            Prediction prediction = new Prediction(
                    user.getId(),
                    user.getUsername(),
                    matchId,
                    match.getCycleNumber(),
                    match.getCurrentInnings(),
                    targetOver,
                    request.bucket()
            );
            saved = predictionRepository.save(prediction);
        }

        return PredictionDto.from(saved);
    }

    @Transactional(readOnly = true)
    public List<PredictionDto> getUserHistory(String userEmail, String matchId) {
        User user = authService.getUserEntity(userEmail);
        List<Prediction> list = (matchId != null && !matchId.isBlank())
                ? predictionRepository.findByUserIdAndMatchIdOrderByCreatedAtDesc(user.getId(), matchId)
                : predictionRepository.findByUserIdOrderByCreatedAtDesc(user.getId());
        return list.stream().map(PredictionDto::from).toList();
    }

    @EventListener
    @Transactional
    public void onOverStarted(OverStartedEvent event) {
        List<Prediction> pending = predictionRepository
                .findByMatchIdAndCycleNumberAndInningsNumberAndTargetOver(
                        event.matchId(), event.cycleNumber(), event.inningsNumber(), event.overNumber()
                );
        int lockedCount = 0;
        for (Prediction p : pending) {
            if (p.getStatus() == PredictionStatus.PENDING) {
                p.setStatus(PredictionStatus.LOCKED);
                predictionRepository.save(p);
                lockedCount++;
            }
        }
        if (lockedCount > 0) {
            wsRegistry.broadcast(event.matchId(), WsMessageDto.live(
                    "PREDICTION_LOCKED",
                    event.matchId(),
                    null,
                    Map.of(
                            "overNumber", event.overNumber(),
                            "displayOver", event.overNumber() + 1,
                            "lockedCount", lockedCount
                    )
            ));
        }
    }

    @EventListener
    @Transactional
    public void onOverCompleted(OverCompletedEvent event) {
        List<Prediction> predictions = predictionRepository
                .findByMatchIdAndCycleNumberAndInningsNumberAndTargetOver(
                        event.matchId(), event.cycleNumber(), event.inningsNumber(), event.overNumber()
                );
        if (predictions.isEmpty()) return;

        PredictionBucket actualBucket = PredictionBucket.fromRuns(event.overRuns());
        int settledCount = 0;
        for (Prediction p : predictions) {
            if (p.getStatus() == PredictionStatus.SETTLED) continue;
            int points = p.getPredictedBucket().calculatePoints(actualBucket);
            p.setActualRuns(event.overRuns());
            p.setActualBucket(actualBucket);
            p.setPointsEarned(points);
            p.setStatus(PredictionStatus.SETTLED);
            p.setSettledAt(Instant.now());
            predictionRepository.save(p);

            User user = userRepository.findById(p.getUserId()).orElse(null);
            if (user != null) {
                user.setTotalPoints(user.getTotalPoints() + points);
                user.setTotalPredictions(user.getTotalPredictions() + 1);
                if (points == 10) {
                    user.setCorrectPredictions(user.getCorrectPredictions() + 1);
                }
                userRepository.save(user);
            }
            settledCount++;
        }

        if (settledCount > 0) {
            log.info("Settled {} predictions for match {} over {} (runs={}, bucket={})",
                    settledCount, event.matchId(), event.overNumber() + 1, event.overRuns(), actualBucket);

            wsRegistry.broadcast(event.matchId(), WsMessageDto.live(
                    "PREDICTION_SETTLED",
                    event.matchId(),
                    null,
                    Map.of(
                            "overNumber", event.overNumber(),
                            "displayOver", event.overNumber() + 1,
                            "actualRuns", event.overRuns(),
                            "actualBucket", actualBucket.name(),
                            "actualLabel", actualBucket.getLabel(),
                            "settledCount", settledCount
                    )
            ));

            wsRegistry.broadcast(event.matchId(), WsMessageDto.live(
                    "LEADERBOARD_UPDATE",
                    event.matchId(),
                    null,
                    leaderboardService.getLeaderboard(null, 25)
            ));
        }
    }

    private int computeUpcomingTargetOver(Match match) {
        int currentOver = match.getActiveLegalBalls() / 6;
        if (match.getActiveLegalBalls() == 0 && match.getCurrentOverLegalBalls() == 0) {
            return 0;
        }
        return currentOver + 1;
    }

    private boolean isOpenForPrediction(Match match, int targetOver) {
        return match.getStatus() == MatchStatus.LIVE && targetOver < match.getOversPerInnings();
    }

    private String resolveLockReason(Match match) {
        if (match.getStatus() == MatchStatus.UPCOMING) {
            return "Match has not started yet.";
        }
        if (match.getStatus() == MatchStatus.INNINGS_BREAK) {
            return "Innings break in progress. Next predictions open when the chase begins.";
        }
        if (match.getStatus() == MatchStatus.COMPLETED) {
            return "Match completed. Awaiting next live cycle.";
        }
        return "No more overs left to predict in this innings.";
    }
}
