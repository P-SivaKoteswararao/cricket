package com.krikbuzz.live.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private Jwt jwt = new Jwt();
    private Cors cors = new Cors();
    private Simulator simulator = new Simulator();
    private Chat chat = new Chat();
    private Ai ai = new Ai();

    public Jwt getJwt() { return jwt; }
    public void setJwt(Jwt jwt) { this.jwt = jwt; }
    public Cors getCors() { return cors; }
    public void setCors(Cors cors) { this.cors = cors; }
    public Simulator getSimulator() { return simulator; }
    public void setSimulator(Simulator simulator) { this.simulator = simulator; }
    public Chat getChat() { return chat; }
    public void setChat(Chat chat) { this.chat = chat; }
    public Ai getAi() { return ai; }
    public void setAi(Ai ai) { this.ai = ai; }

    public static class Jwt {
        private String secret;
        private long expirationMs = 86400000L;

        public String getSecret() { return secret; }
        public void setSecret(String secret) { this.secret = secret; }
        public long getExpirationMs() { return expirationMs; }
        public void setExpirationMs(long expirationMs) { this.expirationMs = expirationMs; }
    }

    public static class Cors {
        private List<String> allowedOrigins = List.of("http://localhost:5173", "http://localhost:3000");

        public List<String> getAllowedOrigins() { return allowedOrigins; }
        public void setAllowedOrigins(List<String> allowedOrigins) { this.allowedOrigins = allowedOrigins; }
    }

    public static class Simulator {
        private boolean autoStart = true;
        private long intervalMs = 3000L;
        private String demoMatchId = "demo";
        private int oversPerInnings = 20;
        private int cyclePauseBalls = 2;

        public boolean isAutoStart() { return autoStart; }
        public void setAutoStart(boolean autoStart) { this.autoStart = autoStart; }
        public long getIntervalMs() { return intervalMs; }
        public void setIntervalMs(long intervalMs) { this.intervalMs = intervalMs; }
        public String getDemoMatchId() { return demoMatchId; }
        public void setDemoMatchId(String demoMatchId) { this.demoMatchId = demoMatchId; }
        public int getOversPerInnings() { return oversPerInnings; }
        public void setOversPerInnings(int oversPerInnings) { this.oversPerInnings = oversPerInnings; }
        public int getCyclePauseBalls() { return cyclePauseBalls; }
        public void setCyclePauseBalls(int cyclePauseBalls) { this.cyclePauseBalls = cyclePauseBalls; }
    }

    public static class Chat {
        private int maxMessages = 5;
        private int windowSeconds = 10;

        public int getMaxMessages() { return maxMessages; }
        public void setMaxMessages(int maxMessages) { this.maxMessages = maxMessages; }
        public int getWindowSeconds() { return windowSeconds; }
        public void setWindowSeconds(int windowSeconds) { this.windowSeconds = windowSeconds; }
    }

    public static class Ai {
        private String provider = "fallback";
        private ProviderConfig gemini = new ProviderConfig();
        private ProviderConfig groq = new ProviderConfig();

        public String getProvider() { return provider; }
        public void setProvider(String provider) { this.provider = provider; }
        public ProviderConfig getGemini() { return gemini; }
        public void setGemini(ProviderConfig gemini) { this.gemini = gemini; }
        public ProviderConfig getGroq() { return groq; }
        public void setGroq(ProviderConfig groq) { this.groq = groq; }

        public static class ProviderConfig {
            private String apiKey = "";
            private String model = "";
            private String baseUrl = "";

            public String getApiKey() { return apiKey; }
            public void setApiKey(String apiKey) { this.apiKey = apiKey; }
            public String getModel() { return model; }
            public void setModel(String model) { this.model = model; }
            public String getBaseUrl() { return baseUrl; }
            public void setBaseUrl(String baseUrl) { this.baseUrl = baseUrl; }
        }
    }
}
