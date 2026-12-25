package com.krikbuzz.live.ball;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BallEventRepository extends JpaRepository<BallEvent, Long> {

    List<BallEvent> findByMatchIdAndSeqGreaterThanOrderBySeqAsc(String matchId, long since, Pageable pageable);

    List<BallEvent> findByMatchIdAndSeqGreaterThanOrderBySeqAsc(String matchId, long since);

    List<BallEvent> findByMatchIdOrderBySeqDesc(String matchId, Pageable pageable);

    List<BallEvent> findByMatchIdAndCycleNumberAndInningsNumberAndOverNumberOrderBySeqAsc(
            String matchId, int cycleNumber, int inningsNumber, int overNumber
    );

    List<BallEvent> findByMatchIdAndCycleNumberAndInningsNumberOrderBySeqDesc(
            String matchId, int cycleNumber, int inningsNumber, Pageable pageable
    );

    Optional<BallEvent> findByMatchIdAndSeq(String matchId, long seq);

    @Query("SELECT COALESCE(MAX(b.seq), 0) FROM BallEvent b WHERE b.matchId = :matchId")
    long findMaxSeqByMatchId(@Param("matchId") String matchId);

    long countByMatchId(String matchId);
}
