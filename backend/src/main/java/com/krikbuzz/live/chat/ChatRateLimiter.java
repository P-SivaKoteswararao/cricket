package com.krikbuzz.live.chat;

import com.krikbuzz.live.config.AppProperties;
import com.krikbuzz.live.exception.RateLimitException;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ChatRateLimiter {

    private final int maxMessages;
    private final long windowMs;
    private final Map<Long, Deque<Long>> userBuckets = new ConcurrentHashMap<>();

    public ChatRateLimiter(AppProperties properties) {
        this.maxMessages = properties.getChat().getMaxMessages();
        this.windowMs = properties.getChat().getWindowSeconds() * 1000L;
    }

    public void checkAndRecord(Long userId) {
        long now = Instant.now().toEpochMilli();
        Deque<Long> timestamps = userBuckets.computeIfAbsent(userId, k -> new ArrayDeque<>());
        synchronized (timestamps) {
            long cutoff = now - windowMs;
            while (!timestamps.isEmpty() && timestamps.peekFirst() <= cutoff) {
                timestamps.pollFirst();
            }
            if (timestamps.size() >= maxMessages) {
                long oldest = timestamps.peekFirst();
                long retryAfterMs = Math.max(1000L, (oldest + windowMs) - now);
                long retryAfterSeconds = (long) Math.ceil(retryAfterMs / 1000.0);
                throw new RateLimitException(
                        "Slow down! You can send at most " + maxMessages + " messages every "
                                + (windowMs / 1000) + " seconds. Try again in " + retryAfterSeconds + "s.",
                        retryAfterSeconds
                );
            }
            timestamps.addLast(now);
        }
    }

    public void resetUser(Long userId) {
        userBuckets.remove(userId);
    }
}
