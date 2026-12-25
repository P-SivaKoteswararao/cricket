package com.krikbuzz.live.prediction;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(
        name = "predictions",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_prediction_user_match_over",
                        columnNames = {"user_id", "match_id", "cycle_number", "innings_number", "target_over"}
                )
        },
        indexes = {
                @Index(name = "idx_pred_match_over", columnList = "match_id, cycle_number, innings_number, target_over"),
                @Index(name = "idx_pred_user", columnList = "user_id, created_at DESC")
        }
)
public class Prediction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(nullable = false, length = 40)
    private String username;

    @Column(name = "match_id", nullable = false, length = 64)
    private String matchId;

    @Column(name = "cycle_number", nullable = false)
    private int cycleNumber = 1;

    @Column(name = "innings_number", nullable = false)
    private int inningsNumber;

    @Column(name = "target_over", nullable = false)
    private int targetOver; // 0-indexed over number (displayed as targetOver + 1)

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PredictionBucket predictedBucket;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private PredictionStatus status = PredictionStatus.PENDING;

    @Column
    private Integer actualRuns;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private PredictionBucket actualBucket;

    @Column(nullable = false)
    private int pointsEarned = 0;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @Column
    private Instant settledAt;

    public Prediction() {}

    public Prediction(
            Long userId,
            String username,
            String matchId,
            int cycleNumber,
            int inningsNumber,
            int targetOver,
            PredictionBucket predictedBucket
    ) {
        this.userId = userId;
        this.username = username;
        this.matchId = matchId;
        this.cycleNumber = cycleNumber;
        this.inningsNumber = inningsNumber;
        this.targetOver = targetOver;
        this.predictedBucket = predictedBucket;
        this.status = PredictionStatus.PENDING;
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getMatchId() { return matchId; }
    public int getCycleNumber() { return cycleNumber; }
    public int getInningsNumber() { return inningsNumber; }
    public int getTargetOver() { return targetOver; }
    public PredictionBucket getPredictedBucket() { return predictedBucket; }
    public void setPredictedBucket(PredictionBucket predictedBucket) { this.predictedBucket = predictedBucket; }
    public PredictionStatus getStatus() { return status; }
    public void setStatus(PredictionStatus status) { this.status = status; }
    public Integer getActualRuns() { return actualRuns; }
    public void setActualRuns(Integer actualRuns) { this.actualRuns = actualRuns; }
    public PredictionBucket getActualBucket() { return actualBucket; }
    public void setActualBucket(PredictionBucket actualBucket) { this.actualBucket = actualBucket; }
    public int getPointsEarned() { return pointsEarned; }
    public void setPointsEarned(int pointsEarned) { this.pointsEarned = pointsEarned; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getSettledAt() { return settledAt; }
    public void setSettledAt(Instant settledAt) { this.settledAt = settledAt; }
}
