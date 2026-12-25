package com.krikbuzz.live.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.krikbuzz.live.config.AppProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;

@Component
public class GeminiAiProvider implements AiProvider {

    private static final Logger log = LoggerFactory.getLogger(GeminiAiProvider.class);

    private final AppProperties.Ai.ProviderConfig config;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;
    private final FallbackGroundedAiProvider fallback;

    public GeminiAiProvider(AppProperties properties, ObjectMapper objectMapper, FallbackGroundedAiProvider fallback) {
        this.config = properties.getAi().getGemini();
        this.objectMapper = objectMapper;
        this.fallback = fallback;
        this.httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    }

    @Override
    public String getProviderName() {
        return "gemini";
    }

    @Override
    public boolean isAvailable() {
        return config.getApiKey() != null && !config.getApiKey().isBlank();
    }

    @Override
    public String generateCommentary(String prompt) {
        return callGemini(
                "You are a crisp, energetic live cricket broadcaster. Write exactly one short sentence (max 24 words) of commentary strictly based on the ball details provided. Never invent scores or names.",
                prompt
        );
    }

    @Override
    public ModerationResult moderateMessage(String message) {
        // Always apply fast deterministic safety check first
        ModerationResult local = fallback.moderateMessage(message);
        if (!local.allowed()) return local;

        try {
            String reply = callGemini(
                    "You are a strict chat moderator for a sports fan chat. Reply ONLY with 'ALLOW' or 'REJECT:<CATEGORY>:<short polite reason>' if the message contains harassment, hate speech, threats, profanity, slurs, or spam.",
                    "Message: " + message
            );
            if (reply != null && reply.toUpperCase().startsWith("REJECT")) {
                String[] parts = reply.split(":", 3);
                String cat = parts.length > 1 ? parts[1].trim() : "MODERATION";
                String reason = parts.length > 2 ? parts[2].trim() : "Your message violates Krikbuzz community guidelines.";
                return ModerationResult.reject(cat, reason);
            }
        } catch (Exception e) {
            log.warn("Gemini moderation call failed, falling back to local check: {}", e.getMessage());
        }
        return ModerationResult.ok();
    }

    @Override
    public String answerMatchQuestion(String systemPrompt, String userQuestion, MatchContextSnapshot snapshot) {
        return callGemini(systemPrompt, userQuestion);
    }

    private String callGemini(String systemPrompt, String userPrompt) {
        try {
            String model = (config.getModel() == null || config.getModel().isBlank()) ? "gemini-1.5-flash" : config.getModel();
            String url = config.getBaseUrl() + "/models/" + model + ":generateContent?key=" + config.getApiKey();

            Map<String, Object> body = Map.of(
                    "system_instruction", Map.of("parts", List.of(Map.of("text", systemPrompt))),
                    "contents", List.of(Map.of("parts", List.of(Map.of("text", userPrompt)))),
                    "generationConfig", Map.of("temperature", 0.2, "maxOutputTokens", 180)
            );

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Content-Type", "application/json")
                    .timeout(Duration.ofSeconds(10))
                    .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(body)))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                JsonNode root = objectMapper.readTree(response.body());
                JsonNode textNode = root.path("candidates").path(0).path("content").path("parts").path(0).path("text");
                if (!textNode.isMissingNode() && !textNode.asText().isBlank()) {
                    return textNode.asText().trim();
                }
            } else {
                log.warn("Gemini API returned HTTP {}", response.statusCode());
            }
        } catch (Exception e) {
            log.warn("Gemini API call error: {}", e.getMessage());
        }
        return null;
    }
}
