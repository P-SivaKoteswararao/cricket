package com.krikbuzz.live.admin;

import com.krikbuzz.live.ai.AiProviderRouter;
import com.krikbuzz.live.ball.BallEventDto;
import com.krikbuzz.live.ball.BallEventRepository;
import com.krikbuzz.live.chat.ChatMessageRepository;
import com.krikbuzz.live.config.AppProperties;
import com.krikbuzz.live.match.Match;
import com.krikbuzz.live.match.MatchDtos.MatchSummaryDto;
import com.krikbuzz.live.match.MatchRepository;
import com.krikbuzz.live.prediction.PredictionRepository;
import com.krikbuzz.live.prediction.PredictionStatus;
import com.krikbuzz.live.simulator.MatchSimulatorService;
import com.krikbuzz.live.user.UserRepository;
import com.krikbuzz.live.websocket.WebSocketSessionRegistry;
import com.krikbuzz.live.websocket.WebSocketSessionRegistry.ConnectedClientInfo;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    public record AdminOverviewDto(
            long totalUsers,
            long totalMatches,
            long totalBallsGenerated,
            long totalChatMessages,
            long pendingPredictions,
            int connectedClientsCount,
            long simulatorIntervalMs,
            String activeAiProvider,
            Instant lastBallGeneratedAt,
            List<MatchSummaryDto> matches,
            List<ConnectedClientInfo> connectedClients,
            List<BallEventDto> recentDemoBalls
    ) {}

    private final UserRepository userRepository;
    private final MatchRepository matchRepository;
    private final BallEventRepository ballEventRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final PredictionRepository predictionRepository;
    private final WebSocketSessionRegistry wsRegistry;
    private final MatchSimulatorService simulatorService;
    private final AiProviderRouter aiProviderRouter;
    private final AppProperties appProperties;

    public AdminController(
            UserRepository userRepository,
            MatchRepository matchRepository,
            BallEventRepository ballEventRepository,
            ChatMessageRepository chatMessageRepository,
            PredictionRepository predictionRepository,
            WebSocketSessionRegistry wsRegistry,
            MatchSimulatorService simulatorService,
            AiProviderRouter aiProviderRouter,
            AppProperties appProperties
    ) {
        this.userRepository = userRepository;
        this.matchRepository = matchRepository;
        this.ballEventRepository = ballEventRepository;
        this.chatMessageRepository = chatMessageRepository;
        this.predictionRepository = predictionRepository;
        this.wsRegistry = wsRegistry;
        this.simulatorService = simulatorService;
        this.aiProviderRouter = aiProviderRouter;
        this.appProperties = appProperties;
    }

    @GetMapping("/overview")
    public ResponseEntity<AdminOverviewDto> overview() {
        List<Match> matches = matchRepository.findAllByOrderByFeaturedDescUpdatedAtDesc();
        List<BallEventDto> recentDemoBalls = ballEventRepository
                .findByMatchIdOrderBySeqDesc("demo", PageRequest.of(0, 12))
                .stream()
                .map(BallEventDto::from)
                .toList();

        return ResponseEntity.ok(new AdminOverviewDto(
                userRepository.count(),
                matches.size(),
                ballEventRepository.count(),
                chatMessageRepository.count(),
                predictionRepository.countByStatus(PredictionStatus.PENDING),
                wsRegistry.getTotalConnectedCount(),
                appProperties.getSimulator().getIntervalMs(),
                aiProviderRouter.getActiveProvider().getProviderName(),
                simulatorService.getLastGeneratedAt(),
                matches.stream().map(MatchSummaryDto::from).toList(),
                wsRegistry.getConnectedClients(),
                recentDemoBalls
        ));
    }

    @PostMapping("/matches/{matchId}/simulate/start")
    public ResponseEntity<MatchSummaryDto> startSimulation(@PathVariable String matchId) {
        return ResponseEntity.ok(simulatorService.setSimulationEnabled(matchId, true));
    }

    @PostMapping("/matches/{matchId}/simulate/stop")
    public ResponseEntity<MatchSummaryDto> stopSimulation(@PathVariable String matchId) {
        return ResponseEntity.ok(simulatorService.setSimulationEnabled(matchId, false));
    }

    @PostMapping("/matches/{matchId}/simulate/step")
    public ResponseEntity<BallEventDto> stepOneBall(@PathVariable String matchId) {
        return ResponseEntity.ok(simulatorService.generateSingleBall(matchId));
    }

    @PostMapping("/matches/{matchId}/simulate/reset")
    public ResponseEntity<MatchSummaryDto> resetCycle(@PathVariable String matchId) {
        return ResponseEntity.ok(simulatorService.resetMatchCycle(matchId));
    }

    @GetMapping("/connections")
    public ResponseEntity<Map<String, Object>> connections() {
        List<ConnectedClientInfo> clients = wsRegistry.getConnectedClients();
        return ResponseEntity.ok(Map.of(
                "total", clients.size(),
                "clients", clients
        ));
    }
}
