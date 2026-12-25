package com.krikbuzz.live.prediction;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PredictionRepository extends JpaRepository<Prediction, Long> {

    Optional<Prediction> findByUserIdAndMatchIdAndCycleNumberAndInningsNumberAndTargetOver(
            Long userId, String matchId, int cycleNumber, int inningsNumber, int targetOver
    );

    List<Prediction> findByMatchIdAndCycleNumberAndInningsNumberAndTargetOver(
            String matchId, int cycleNumber, int inningsNumber, int targetOver
    );

    List<Prediction> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<Prediction> findByUserIdAndMatchIdOrderByCreatedAtDesc(Long userId, String matchId);

    long countByStatus(PredictionStatus status);
}
