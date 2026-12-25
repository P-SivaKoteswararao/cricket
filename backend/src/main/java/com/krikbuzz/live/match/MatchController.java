package com.krikbuzz.live.match;

import com.krikbuzz.live.match.MatchDtos.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/matches")
public class MatchController {

    private final MatchService matchService;

    public MatchController(MatchService matchService) {
        this.matchService = matchService;
    }

    @GetMapping
    public ResponseEntity<List<MatchSummaryDto>> listMatches(
            @RequestParam(required = false) MatchStatus status
    ) {
        return ResponseEntity.ok(matchService.getAllMatches(status));
    }

    @GetMapping("/{matchId}")
    public ResponseEntity<MatchDetailDto> getMatch(@PathVariable String matchId) {
        return ResponseEntity.ok(matchService.getMatchDetail(matchId));
    }

    @GetMapping("/{matchId}/scorecard")
    public ResponseEntity<List<InningsScorecardDto>> getScorecard(@PathVariable String matchId) {
        return ResponseEntity.ok(matchService.getScorecards(matchId));
    }

    @GetMapping("/{matchId}/overs")
    public ResponseEntity<List<OverSummaryDto>> getOvers(@PathVariable String matchId) {
        return ResponseEntity.ok(matchService.getOverSummaries(matchId));
    }
}
