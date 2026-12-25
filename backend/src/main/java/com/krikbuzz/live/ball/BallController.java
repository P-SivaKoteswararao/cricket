package com.krikbuzz.live.ball;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/matches/{matchId}/balls")
public class BallController {

    private final BallEventService ballEventService;

    public BallController(BallEventService ballEventService) {
        this.ballEventService = ballEventService;
    }

    @GetMapping
    public ResponseEntity<List<BallEventDto>> getBalls(
            @PathVariable String matchId,
            @RequestParam(required = false) Long since,
            @RequestParam(defaultValue = "60") int limit
    ) {
        if (since != null) {
            return ResponseEntity.ok(ballEventService.getBallsSince(matchId, since, limit));
        }
        return ResponseEntity.ok(ballEventService.getRecentBalls(matchId, limit));
    }
}
