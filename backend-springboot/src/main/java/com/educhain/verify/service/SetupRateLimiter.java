package com.educhain.verify.service;

import com.educhain.verify.exception.RateLimitExceededException;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class SetupRateLimiter {
    private static final int MAX_ATTEMPTS = 5;
    private static final Duration WINDOW = Duration.ofMinutes(10);
    private final Map<String, AttemptWindow> attempts = new ConcurrentHashMap<>();

    public void check(String clientIp) {
        String key = clientIp == null || clientIp.isBlank() ? "unknown" : clientIp;
        Instant now = Instant.now();
        AttemptWindow window = attempts.compute(key, (ignored, current) -> {
            if (current == null || current.startedAt().plus(WINDOW).isBefore(now)) {
                return new AttemptWindow(now, 1);
            }
            return new AttemptWindow(current.startedAt(), current.count() + 1);
        });
        if (window.count() > MAX_ATTEMPTS) {
            throw new RateLimitExceededException("Quá nhiều yêu cầu khởi tạo. Vui lòng thử lại sau.");
        }
    }

    public void clear(String clientIp) {
        attempts.remove(clientIp == null || clientIp.isBlank() ? "unknown" : clientIp);
    }

    private record AttemptWindow(Instant startedAt, int count) {}
}
