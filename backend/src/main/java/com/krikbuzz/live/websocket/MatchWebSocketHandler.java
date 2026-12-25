package com.krikbuzz.live.websocket;

import com.krikbuzz.live.auth.JwtService;
import com.krikbuzz.live.ball.BallEvent;
import com.krikbuzz.live.ball.BallEventDto;
import com.krikbuzz.live.ball.BallEventRepository;
import com.krikbuzz.live.match.Match;
import com.krikbuzz.live.match.MatchDtos;
import com.krikbuzz.live.match.MatchRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.Map;

@Component
public class MatchWebSocketHandler extends TextWebSocketHandler {

    private static final Logger log = LoggerFactory.getLogger(MatchWebSocketHandler.class);

    private final WebSocketSessionRegistry registry;
    private final BallEventRepository ballEventRepository;
    private final MatchRepository matchRepository;
    private final JwtService jwtService;

    public MatchWebSocketHandler(
            WebSocketSessionRegistry registry,
            BallEventRepository ballEventRepository,
            MatchRepository matchRepository,
            JwtService jwtService
    ) {
        this.registry = registry;
        this.ballEventRepository = ballEventRepository;
        this.matchRepository = matchRepository;
        this.jwtService = jwtService;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        Map<String, String> params = extractQueryParams(session.getUri());
        String matchId = params.getOrDefault("matchId", "demo").trim();
        if (matchId.isEmpty()) {
            matchId = "demo";
        }
        long since = parseLong(params.get("since"), 0L);
        String username = resolveUsername(params.get("token"));

        WebSocketSessionRegistry.ClientSession client = registry.register(matchId, session, username, since);
        session.getAttributes().put("matchId", matchId);

        try {
            // Send match snapshot meta first
            Match match = matchRepository.findById(matchId).orElse(null);
            if (match != null) {
                registry.sendDirect(client, WsMessageDto.live(
                        "CONNECTED",
                        matchId,
                        since,
                        Map.of(
                                "matchId", matchId,
                                "since", since,
                                "latestSeq", match.getLastSeq(),
                                "simulationEnabled", match.isSimulationEnabled(),
                                "match", MatchDtos.MatchSummaryDto.from(match)
                        )
                ));
            }

            // Replay all missed balls strictly in ascending seq order
            List<BallEvent> missed = ballEventRepository.findByMatchIdAndSeqGreaterThanOrderBySeqAsc(matchId, since);
            long lastReplayedSeq = since;
            for (BallEvent ball : missed) {
                registry.sendDirect(client, WsMessageDto.replay("BALL", matchId, ball.getSeq(), BallEventDto.from(ball)));
                if (ball.getSeq() > lastReplayedSeq) {
                    lastReplayedSeq = ball.getSeq();
                }
            }

            // Signal replay completion before draining live buffer
            registry.sendDirect(client, WsMessageDto.replay(
                    "REPLAY_COMPLETE",
                    matchId,
                    lastReplayedSeq,
                    Map.of("replayedCount", missed.size(), "lastSeq", lastReplayedSeq)
            ));

            // Flush any live events buffered during replay, deduplicating by seq
            synchronized (client) {
                WsMessageDto buffered;
                while ((buffered = client.getReplayBuffer().poll()) != null) {
                    if (buffered.seq() == null || buffered.seq() > lastReplayedSeq) {
                        registry.sendDirect(client, buffered);
                        if (buffered.seq() != null && buffered.seq() > lastReplayedSeq) {
                            lastReplayedSeq = buffered.seq();
                        }
                    }
                }
                client.setReplaying(false);
            }
        } catch (Exception e) {
            log.warn("Error during WS replay for match={} session={}: {}", matchId, session.getId(), e.getMessage());
            client.setReplaying(false);
        }
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) {
        String payload = message.getPayload();
        if (payload != null && payload.toUpperCase().contains("PING")) {
            String matchId = (String) session.getAttributes().getOrDefault("matchId", "demo");
            try {
                synchronized (session) {
                    if (session.isOpen()) {
                        session.sendMessage(new TextMessage(
                                "{\"type\":\"PONG\",\"matchId\":\"" + matchId + "\"}"
                        ));
                    }
                }
            } catch (Exception ignored) {
            }
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        String matchId = (String) session.getAttributes().get("matchId");
        if (matchId != null) {
            registry.unregister(matchId, session.getId());
        }
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) {
        String matchId = (String) session.getAttributes().get("matchId");
        if (matchId != null) {
            registry.unregister(matchId, session.getId());
        }
    }

    private Map<String, String> extractQueryParams(URI uri) {
        if (uri == null) return Map.of();
        return UriComponentsBuilder.fromUri(uri).build().getQueryParams().toSingleValueMap();
    }

    private long parseLong(String value, long fallback) {
        if (value == null || value.isBlank()) return fallback;
        try {
            return Math.max(0L, Long.parseLong(value.trim()));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private String resolveUsername(String token) {
        if (token == null || token.isBlank()) return "guest";
        try {
            if (jwtService.isValid(token.trim())) {
                String username = jwtService.extractUsername(token.trim());
                return username != null ? username : "fan";
            }
        } catch (Exception ignored) {
        }
        return "guest";
    }
}
