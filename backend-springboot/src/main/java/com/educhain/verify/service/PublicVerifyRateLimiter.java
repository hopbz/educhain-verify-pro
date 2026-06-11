package com.educhain.verify.service;

import com.educhain.verify.exception.RateLimitExceededException;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class PublicVerifyRateLimiter {
    private static final int MAX_REQUESTS = 60;
    private static final Duration WINDOW = Duration.ofMinutes(1);
    private final Map<String, AttemptWindow> requests = new ConcurrentHashMap<>();

    public void check(String clientIp) {
        String key = normalize(clientIp);
        Instant now = Instant.now();
        AttemptWindow window = requests.compute(key, (ignored, current) -> {
            if (current == null || !now.isBefore(current.startedAt().plus(WINDOW))) {
                return new AttemptWindow(now, 1);
            }
            return new AttemptWindow(current.startedAt(), current.count() + 1);
        });
        if (window.count() > MAX_REQUESTS) {
            throw new RateLimitExceededException("Qua nhieu yeu cau xac minh. Vui long thu lai sau.");
        }
    }

    private String normalize(String clientIp) {
        return clientIp == null || clientIp.isBlank() ? "unknown" : clientIp.trim();
    }

    private record AttemptWindow(Instant startedAt, int count) {}
}
