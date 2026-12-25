package com.krikbuzz.live.ai;

import com.krikbuzz.live.ball.BallEvent;
import com.krikbuzz.live.ball.BallEventRepository;
import com.krikbuzz.live.simulator.MatchEvents.BallGeneratedEvent;
import com.krikbuzz.live.websocket.WebSocketSessionRegistry;
import com.krikbuzz.live.websocket.WsMessageDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class AiCommentaryService {

    private static final Logger log = LoggerFactory.getLogger(AiCommentaryService.class);

    private final AiProviderRouter providerRouter;
    private final BallEventRepository ballEventRepository;
    private final WebSocketSessionRegistry wsRegistry;

    public AiCommentaryService(
            AiProviderRouter providerRouter,
            BallEventRepository ballEventRepository,
            WebSocketSessionRegistry wsRegistry
    ) {
        this.providerRouter = providerRouter;
        this.ballEventRepository = ballEventRepository;
        this.wsRegistry = wsRegistry;
    }

    @Async("aiCommentaryExecutor")
    @EventListener
    public void onBallGenerated(BallGeneratedEvent event) {
        try {
            BallEvent ball = ballEventRepository.findById(event.ballEvent().getId()).orElse(null);
            if (ball == null) return;

            String prompt = String.format(
                    "Ball %s: bowler=%s, batter=%s, badge=%s, runs=%d, extra=%s, wicket=%s (%s), score=%d/%d (%s ov).",
                    ball.getOverNumber() + "." + ball.getBallInOver(),
                    ball.getBowlerName(),
                    ball.getBatterName(),
                    ball.getBadge(),
                    ball.getTotalRuns(),
                    ball.getExtraType(),
                    ball.isWicket(),
                    ball.getWicketType(),
                    ball.getTeamScore(),
                    ball.getTeamWickets(),
                    ball.getOversDisplay()
            );

            AiProvider provider = providerRouter.getActiveProvider();
            String commentary = provider.generateCommentary(prompt);
            String status = "READY";
            if (commentary == null || commentary.isBlank()) {
                commentary = providerRouter.getFallbackProvider().generateCommentary(prompt);
                status = "FALLBACK";
            } else if ("grounded-local".equals(provider.getProviderName())) {
                status = "FALLBACK";
            }

            ball.setAiCommentary(commentary);
            ball.setCommentaryStatus(status);
            ballEventRepository.save(ball);

            wsRegistry.broadcast(event.matchId(), WsMessageDto.live(
                    "BALL_COMMENTARY",
                    event.matchId(),
                    ball.getSeq(),
                    Map.of(
                            "seq", ball.getSeq(),
                            "aiCommentary", commentary,
                            "commentaryStatus", status,
                            "provider", provider.getProviderName()
                    )
            ));
        } catch (Exception e) {
            log.warn("Async AI commentary generation failed for match {}: {}", event.matchId(), e.getMessage());
        }
    }
}
