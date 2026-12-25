package com.krikbuzz.live.prediction;

import com.krikbuzz.live.prediction.PredictionDtos.PredictionDto;
import com.krikbuzz.live.prediction.PredictionDtos.SubmitPredictionRequest;
import com.krikbuzz.live.prediction.PredictionDtos.UpcomingOverContextDto;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class PredictionController {

    private final PredictionService predictionService;

    public PredictionController(PredictionService predictionService) {
        this.predictionService = predictionService;
    }

    @GetMapping("/matches/{matchId}/predictions/upcoming")
    public ResponseEntity<UpcomingOverContextDto> getUpcoming(
            @PathVariable String matchId,
            Authentication authentication
    ) {
        String email = authentication != null ? authentication.getName() : null;
        return ResponseEntity.ok(predictionService.getUpcomingContext(matchId, email));
    }

    @PostMapping("/matches/{matchId}/predictions")
    public ResponseEntity<PredictionDto> submit(
            @PathVariable String matchId,
            @Valid @RequestBody SubmitPredictionRequest request,
            Authentication authentication
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(predictionService.submitPrediction(matchId, authentication.getName(), request));
    }

    @GetMapping("/predictions/me")
    public ResponseEntity<List<PredictionDto>> myHistory(
            @RequestParam(required = false) String matchId,
            Authentication authentication
    ) {
        return ResponseEntity.ok(predictionService.getUserHistory(authentication.getName(), matchId));
    }
}
