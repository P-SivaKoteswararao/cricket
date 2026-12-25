package com.krikbuzz.live.match;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BowlingStatRepository extends JpaRepository<BowlingStat, Long> {
    List<BowlingStat> findByMatchIdAndCycleNumberAndInningsNumberOrderByBowlingOrderAsc(
            String matchId, int cycleNumber, int inningsNumber
    );

    Optional<BowlingStat> findByMatchIdAndCycleNumberAndInningsNumberAndBowlerName(
            String matchId, int cycleNumber, int inningsNumber, String bowlerName
    );
}
