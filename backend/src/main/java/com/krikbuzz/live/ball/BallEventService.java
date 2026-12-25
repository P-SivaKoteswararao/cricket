package com.krikbuzz.live.ball;

import com.krikbuzz.live.match.MatchRepository;
import com.krikbuzz.live.exception.ResourceNotFoundException;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BallEventService {

    private final BallEventRepository ballEventRepository;
    private final MatchRepository matchRepository;

    public BallEventService(BallEventRepository ballEventRepository, MatchRepository matchRepository) {
        this.ballEventRepository = ballEventRepository;
        this.matchRepository = matchRepository;
    }

    @Transactional(readOnly = true)
    public List<BallEventDto> getBallsSince(String matchId, long since, int limit) {
        if (!matchRepository.existsById(matchId)) {
            throw new ResourceNotFoundException("Match not found: " + matchId);
        }
        int safeLimit = Math.max(1, Math.min(limit, 500));
        return ballEventRepository.findByMatchIdAndSeqGreaterThanOrderBySeqAsc(
                        matchId, Math.max(0L, since), PageRequest.of(0, safeLimit)
                )
                .stream()
                .map(BallEventDto::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<BallEventDto> getRecentBalls(String matchId, int limit) {
        if (!matchRepository.existsById(matchId)) {
            throw new ResourceNotFoundException("Match not found: " + matchId);
        }
        int safeLimit = Math.max(1, Math.min(limit, 200));
        return ballEventRepository.findByMatchIdOrderBySeqDesc(matchId, PageRequest.of(0, safeLimit))
                .stream()
                .map(BallEventDto::from)
                .toList();
    }
}
