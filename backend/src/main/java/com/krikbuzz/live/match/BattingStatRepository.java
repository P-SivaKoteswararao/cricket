package com.krikbuzz.live.match;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BattingStatRepository extends JpaRepository<BattingStat, Long> {
    List<BattingStat> findByMatchIdAndCycleNumberAndInningsNumberOrderByBattingOrderAsc(
            String matchId, int cycleNumber, int inningsNumber
    );

    Optional<BattingStat> findByMatchIdAndCycleNumberAndInningsNumberAndPlayerName(
            String matchId, int cycleNumber, int inningsNumber, String playerName
    );
}
