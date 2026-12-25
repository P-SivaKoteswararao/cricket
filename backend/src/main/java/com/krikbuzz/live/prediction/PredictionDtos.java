package com.krikbuzz.live.prediction;

import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.List;

public final class PredictionDtos {

    private PredictionDtos() {}

    public record SubmitPredictionRequest(
            @NotNull(message = "Prediction bucket is required")
            PredictionBucket bucket,
            Integer targetOver
    ) {}

    public record PredictionDto(
            Long id,
            Long userId,
            String username,
            String matchId,
            int cycleNumber,
            int inningsNumber,
            int targetOver,
            int displayOver,
            PredictionBucket predictedBucket,
            String predictedLabel,
            PredictionStatus status,
            Integer actualRuns,
            PredictionBucket actualBucket,
            String actualLabel,
            int pointsEarned,
            Instant createdAt,
            Instant settledAt
    ) {
        public static PredictionDto from(Prediction p) {
            return new PredictionDto(
                    p.getId(),
                    p.getUserId(),
                    p.getUsername(),
                    p.getMatchId(),
                    p.getCycleNumber(),
                    p.getInningsNumber(),
                    p.getTargetOver(),
                    p.getTargetOver() + 1,
                    p.getPredictedBucket(),
                    p.getPredictedBucket().getLabel(),
                    p.getStatus(),
                    p.getActualRuns(),
                    p.getActualBucket(),
                    p.getActualBucket() != null ? p.getActualBucket().getLabel() : null,
                    p.getPointsEarned(),
                    p.getCreatedAt(),
                    p.getSettledAt()
            );
        }
    }

    public record UpcomingOverContextDto(
            String matchId,
            int cycleNumber,
            int inningsNumber,
            int currentOver,
            int targetOver,
            int displayTargetOver,
            boolean openForPredictions,
            String lockReason,
            int ballsRemainingInCurrentOver,
            PredictionDto existingPrediction,
            List<PredictionDto> history
    ) {}
}
