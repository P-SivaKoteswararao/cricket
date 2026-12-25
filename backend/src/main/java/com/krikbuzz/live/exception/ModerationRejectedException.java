package com.krikbuzz.live.exception;

public class ModerationRejectedException extends RuntimeException {
    private final String category;

    public ModerationRejectedException(String message, String category) {
        super(message);
        this.category = category;
    }

    public String getCategory() {
        return category;
    }
}
