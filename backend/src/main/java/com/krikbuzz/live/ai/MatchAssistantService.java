package com.krikbuzz.live.ai;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class MatchAssistantService {

    public record AskRequest(
            @NotBlank(message = "Please enter a question.")
            @Size(max = 300, message = "Question must be 300 characters or fewer.")
            String question
    ) {}

    public record AskResponse(
            String matchId,
            String question,
            String answer,
            String provider,
            boolean grounded,
            Instant answeredAt
    ) {}

    private final MatchContextBuilder contextBuilder;
    private final AiProviderRouter providerRouter;
    private final ObjectMapper objectMapper;

    public MatchAssistantService(
            MatchContextBuilder contextBuilder,
            AiProviderRouter providerRouter,
            ObjectMapper objectMapper
    ) {
        this.contextBuilder = contextBuilder;
        this.providerRouter = providerRouter;
        this.objectMapper = objectMapper;
    }

    public AskResponse ask(String matchId, String question) {
        MatchContextSnapshot snapshot = contextBuilder.buildSnapshot(matchId);
        String snapshotJson;
        try {
            snapshotJson = objectMapper.writeValueAsString(snapshot);
        } catch (Exception e) {
            snapshotJson = snapshot.toString();
        }

        String systemPrompt = """
                You are "Ask the Match", the Krikbuzz Live AI cricket analyst.
                RULES:
                1. Answer concisely (1-3 sentences) using ONLY facts from the VERIFIED_MATCH_DATA JSON below.
                2. NEVER invent, guess, or extrapolate any statistics, player names, runs, wickets, or overs.
                3. If the data does not contain the answer, say clearly that it is not available in the current match record.
                VERIFIED_MATCH_DATA:
                """ + snapshotJson;

        AiProvider active = providerRouter.getActiveProvider();
        String answer = active.answerMatchQuestion(systemPrompt, question, snapshot);
        String usedProvider = active.getProviderName();

        if (answer == null || answer.isBlank()) {
            answer = providerRouter.getFallbackProvider().answerMatchQuestion(systemPrompt, question, snapshot);
            usedProvider = providerRouter.getFallbackProvider().getProviderName();
        }

        return new AskResponse(matchId, question, answer, usedProvider, true, Instant.now());
    }
}
