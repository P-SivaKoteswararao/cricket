package com.krikbuzz.live.simulator;

import com.krikbuzz.live.ball.BallEvent;
import com.krikbuzz.live.ball.BallEventDto;
import com.krikbuzz.live.config.AppProperties;
import com.krikbuzz.live.match.Match;
import com.krikbuzz.live.match.MatchDtos;
import com.krikbuzz.live.match.MatchRepository;
import com.krikbuzz.live.match.MatchStatus;
import com.krikbuzz.live.simulator.MatchEvents.BallGeneratedEvent;
import com.krikbuzz.live.simulator.MatchEvents.OverCompletedEvent;
import com.krikbuzz.live.simulator.MatchEvents.OverStartedEvent;
import com.krikbuzz.live.simulator.MatchScoringService.ScoringResult;
import com.krikbuzz.live.websocket.WebSocketSessionRegistry;
import com.krikbuzz.live.websocket.WsMessageDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class MatchSimulatorService {

    private static final Logger log = LoggerFactory.getLogger(MatchSimulatorService.class);

    private final MatchRepository matchRepository;
    private final MatchScoringService scoringService;
    private final BallOutcomeGenerator outcomeGenerator;
    private final WebSocketSessionRegistry wsRegistry;
    private final ApplicationEventPublisher eventPublisher;
    private final AppProperties appProperties;

    private final Map<String, AtomicInteger> pauseCounters = new ConcurrentHashMap<>();
    private volatile Instant lastGeneratedAt;

    public MatchSimulatorService(
            MatchRepository matchRepository,
            MatchScoringService scoringService,
            BallOutcomeGenerator outcomeGenerator,
            WebSocketSessionRegistry wsRegistry,
            ApplicationEventPublisher eventPublisher,
            AppProperties appProperties
    ) {
        this.matchRepository = matchRepository;
        this.scoringService = scoringService;
        this.outcomeGenerator = outcomeGenerator;
        this.wsRegistry = wsRegistry;
        this.eventPublisher = eventPublisher;
        this.appProperties = appProperties;
    }

    @Scheduled(fixedRateString = "${app.simulator.interval-ms:3000}", initialDelay = 3000)
    public void tick() {
        for (Match match : matchRepository.findBySimulationEnabledTrue()) {
            try {
                if (match.getStatus() == MatchStatus.INNINGS_BREAK || match.getStatus() == MatchStatus.COMPLETED) {
                    AtomicInteger counter = pauseCounters.computeIfAbsent(match.getId(), k -> new AtomicInteger(0));
                    if (counter.incrementAndGet() < appProperties.getSimulator().getCyclePauseBalls()) {
                        continue;
                    }
                    counter.set(0);
                }
                generateSingleBall(match.getId());
            } catch (Exception e) {
                log.error("Simulator error for match {}: {}", match.getId(), e.getMessage(), e);
            }
        }
    }

    public BallEventDto generateSingleBall(String matchId) {
        Match match = matchRepository.findById(matchId).orElseThrow();
        int currentOver = match.getActiveLegalBalls() / 6;
        BallOutcomeGenerator.BallOutcome outcome = outcomeGenerator.generate(currentOver, match.getOversPerInnings());
        ScoringResult result = scoringService.applyBall(matchId, outcome);
        lastGeneratedAt = Instant.now();

        BallEvent ball = result.ballEvent();
        BallEventDto dto = BallEventDto.from(ball);
        Match updatedMatch = result.match();

        // Publish prediction lock / settle events synchronously so state is always consistent
        if (result.overStarted()) {
            eventPublisher.publishEvent(new OverStartedEvent(
                    matchId, updatedMatch.getCycleNumber(), ball.getInningsNumber(), ball.getOverNumber()
            ));
        }
        if (result.overCompleted()) {
            eventPublisher.publishEvent(new OverCompletedEvent(
                    matchId, updatedMatch.getCycleNumber(), ball.getInningsNumber(),
                    result.completedOverNumber(), result.completedOverRuns()
            ));
        }

        // Broadcast live ball event immediately via WebSocket (never wait for AI commentary!)
        Map<String, Object> wsPayload = new LinkedHashMap<>();
        wsPayload.put("ball", dto);
        wsPayload.put("match", MatchDtos.MatchSummaryDto.from(updatedMatch));
        wsPayload.put("strikerName", updatedMatch.getStrikerName() != null ? updatedMatch.getStrikerName() : "");
        wsPayload.put("nonStrikerName", updatedMatch.getNonStrikerName() != null ? updatedMatch.getNonStrikerName() : "");
        wsPayload.put("currentBowlerName", updatedMatch.getCurrentBowlerName() != null ? updatedMatch.getCurrentBowlerName() : "");
        wsPayload.put("partnershipRuns", updatedMatch.getPartnershipRuns());
        wsPayload.put("partnershipBalls", updatedMatch.getPartnershipBalls());
        wsPayload.put("currentOverRuns", updatedMatch.getCurrentOverRuns());
        wsPayload.put("currentOverLegalBalls", updatedMatch.getCurrentOverLegalBalls());
        wsPayload.put("totalFours", updatedMatch.getTotalFours());
        wsPayload.put("totalSixes", updatedMatch.getTotalSixes());
        wsPayload.put("extrasTotal", updatedMatch.getExtrasTotal());

        wsRegistry.broadcast(matchId, WsMessageDto.live(
                "BALL",
                matchId,
                ball.getSeq(),
                wsPayload
        ));

        // Publish async AI commentary event
        eventPublisher.publishEvent(new BallGeneratedEvent(matchId, ball));
        return dto;
    }

    @Transactional
    public MatchDtos.MatchSummaryDto setSimulationEnabled(String matchId, boolean enabled) {
        Match match = matchRepository.findById(matchId).orElseThrow();
        match.setSimulationEnabled(enabled);
        if (enabled && match.getStatus() == MatchStatus.UPCOMING) {
            scoringService.initializeInnings(match, 1);
        }
        match.setUpdatedAt(Instant.now());
        Match saved = matchRepository.save(match);

        wsRegistry.broadcast(matchId, WsMessageDto.live(
                "MATCH_STATUS",
                matchId,
                saved.getLastSeq(),
                Map.of(
                        "simulationEnabled", saved.isSimulationEnabled(),
                        "status", saved.getStatus().name(),
                        "statusText", saved.getStatusText() != null ? saved.getStatusText() : "",
                        "match", MatchDtos.MatchSummaryDto.from(saved)
                )
        ));
        return MatchDtos.MatchSummaryDto.from(saved);
    }

    @Transactional
    public MatchDtos.MatchSummaryDto resetMatchCycle(String matchId) {
        Match match = matchRepository.findById(matchId).orElseThrow();
        Match reset = scoringService.startNewDemoCycle(match);
        pauseCounters.remove(matchId);
        wsRegistry.broadcast(matchId, WsMessageDto.live(
                "MATCH_STATUS",
                matchId,
                reset.getLastSeq(),
                Map.of(
                        "simulationEnabled", reset.isSimulationEnabled(),
                        "status", reset.getStatus().name(),
                        "statusText", reset.getStatusText() != null ? reset.getStatusText() : "",
                        "resetCycle", reset.getCycleNumber(),
                        "match", MatchDtos.MatchSummaryDto.from(reset)
                )
        ));
        return MatchDtos.MatchSummaryDto.from(reset);
    }

    public Instant getLastGeneratedAt() {
        return lastGeneratedAt;
    }
}
