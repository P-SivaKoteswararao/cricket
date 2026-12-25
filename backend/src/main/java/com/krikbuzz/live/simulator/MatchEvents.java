package com.krikbuzz.live.simulator;

import com.krikbuzz.live.ball.BallEvent;

public final class MatchEvents {

    private MatchEvents() {}

    public record OverStartedEvent(
            String matchId,
            int cycleNumber,
            int inningsNumber,
            int overNumber
    ) {}

    public record OverCompletedEvent(
            String matchId,
            int cycleNumber,
            int inningsNumber,
            int overNumber,
            int overRuns
    ) {}

    public record BallGeneratedEvent(
            String matchId,
            BallEvent ballEvent
    ) {}
}
