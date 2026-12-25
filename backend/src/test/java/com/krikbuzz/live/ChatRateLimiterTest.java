package com.krikbuzz.live;

import com.krikbuzz.live.chat.ChatRateLimiter;
import com.krikbuzz.live.config.AppProperties;
import com.krikbuzz.live.exception.RateLimitException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ChatRateLimiterTest {

    @Test
    void enforcesFiveMessagesPerTenSeconds() {
        AppProperties props = new AppProperties();
        props.getChat().setMaxMessages(5);
        props.getChat().setWindowSeconds(10);

        ChatRateLimiter limiter = new ChatRateLimiter(props);

        for (int i = 0; i < 5; i++) {
            assertDoesNotThrow(() -> limiter.checkAndRecord(42L));
        }

        assertThrows(RateLimitException.class, () -> limiter.checkAndRecord(42L));
        assertDoesNotThrow(() -> limiter.checkAndRecord(99L));
    }
}
