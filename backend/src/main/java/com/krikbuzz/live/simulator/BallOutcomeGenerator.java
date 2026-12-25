package com.krikbuzz.live.simulator;

import com.krikbuzz.live.ball.ExtraType;
import com.krikbuzz.live.ball.WicketType;
import org.springframework.stereotype.Component;

import java.util.Random;

@Component
public class BallOutcomeGenerator {

    private final Random random = new Random();

    public record BallOutcome(
            int runsOffBat,
            int extraRuns,
            ExtraType extraType,
            boolean wicket,
            WicketType wicketType,
            boolean legalDelivery
    ) {
        public int totalRuns() {
            return runsOffBat + extraRuns;
        }
    }

    public BallOutcome generate(int overNumber, int oversPerInnings) {
        int roll = random.nextInt(100);
        boolean isDeathOver = overNumber >= Math.max(0, oversPerInnings - 4);
        boolean isPowerplay = overNumber < 6;

        // Extras: ~5%
        if (roll < 3) {
            return new BallOutcome(0, 1, ExtraType.WIDE, false, WicketType.NONE, false);
        }
        if (roll == 3) {
            int batRuns = random.nextBoolean() ? 1 : 4;
            return new BallOutcome(batRuns, 1, ExtraType.NO_BALL, false, WicketType.NONE, false);
        }
        if (roll == 4) {
            return new BallOutcome(0, 1, ExtraType.LEG_BYE, false, WicketType.NONE, true);
        }

        // Wicket: ~6% (slightly higher in death overs)
        int wicketThreshold = isDeathOver ? 12 : 10;
        if (roll < wicketThreshold) {
            WicketType[] types = {
                    WicketType.CAUGHT, WicketType.BOWLED, WicketType.LBW, WicketType.CAUGHT, WicketType.STUMPED
            };
            WicketType chosen = types[random.nextInt(types.length)];
            return new BallOutcome(0, 0, ExtraType.NONE, true, chosen, true);
        }

        // Boundaries more frequent in powerplay / death overs
        int sixCutoff = isDeathOver ? 26 : (isPowerplay ? 20 : 18);
        int fourCutoff = isDeathOver ? 44 : (isPowerplay ? 38 : 32);

        if (roll < sixCutoff) {
            return new BallOutcome(6, 0, ExtraType.NONE, false, WicketType.NONE, true);
        }
        if (roll < fourCutoff) {
            return new BallOutcome(4, 0, ExtraType.NONE, false, WicketType.NONE, true);
        }
        if (roll < 47) {
            return new BallOutcome(3, 0, ExtraType.NONE, false, WicketType.NONE, true);
        }
        if (roll < 59) {
            return new BallOutcome(2, 0, ExtraType.NONE, false, WicketType.NONE, true);
        }
        if (roll < 82) {
            return new BallOutcome(1, 0, ExtraType.NONE, false, WicketType.NONE, true);
        }
        return new BallOutcome(0, 0, ExtraType.NONE, false, WicketType.NONE, true);
    }
}
