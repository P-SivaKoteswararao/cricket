package com.krikbuzz.live.ai;

import com.krikbuzz.live.config.AppProperties;
import org.springframework.stereotype.Component;

@Component
public class AiProviderRouter {

    private final AppProperties properties;
    private final GeminiAiProvider geminiProvider;
    private final GroqAiProvider groqProvider;
    private final FallbackGroundedAiProvider fallbackProvider;

    public AiProviderRouter(
            AppProperties properties,
            GeminiAiProvider geminiProvider,
            GroqAiProvider groqProvider,
            FallbackGroundedAiProvider fallbackProvider
    ) {
        this.properties = properties;
        this.geminiProvider = geminiProvider;
        this.groqProvider = groqProvider;
        this.fallbackProvider = fallbackProvider;
    }

    public AiProvider getActiveProvider() {
        String configured = properties.getAi().getProvider();
        if ("gemini".equalsIgnoreCase(configured) && geminiProvider.isAvailable()) {
            return geminiProvider;
        }
        if ("groq".equalsIgnoreCase(configured) && groqProvider.isAvailable()) {
            return groqProvider;
        }
        if (geminiProvider.isAvailable()) return geminiProvider;
        if (groqProvider.isAvailable()) return groqProvider;
        return fallbackProvider;
    }

    public FallbackGroundedAiProvider getFallbackProvider() {
        return fallbackProvider;
    }
}
