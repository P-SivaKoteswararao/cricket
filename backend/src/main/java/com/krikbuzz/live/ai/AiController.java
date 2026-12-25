package com.krikbuzz.live.ai;

import com.krikbuzz.live.ai.MatchAssistantService.AskRequest;
import com.krikbuzz.live.ai.MatchAssistantService.AskResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/matches/{matchId}/ai")
public class AiController {

    private final MatchAssistantService assistantService;

    public AiController(MatchAssistantService assistantService) {
        this.assistantService = assistantService;
    }

    @PostMapping("/ask")
    public ResponseEntity<AskResponse> ask(
            @PathVariable String matchId,
            @Valid @RequestBody AskRequest request
    ) {
        return ResponseEntity.ok(assistantService.ask(matchId, request.question().trim()));
    }
}
