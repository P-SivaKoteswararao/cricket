package com.krikbuzz.live.ai;

public interface AiProvider {

    record ModerationResult(boolean allowed, String category, String reason) {
        public static ModerationResult ok() {
            return new ModerationResult(true, "CLEAN", null);
        }
        public static ModerationResult reject(String category, String reason) {
            return new ModerationResult(false, category, reason);
        }
    }

    String getProviderName();

    boolean isAvailable();

    String generateCommentary(String prompt);

    ModerationResult moderateMessage(String message);

    String answerMatchQuestion(String systemPrompt, String userQuestion, MatchContextSnapshot snapshot);
}
