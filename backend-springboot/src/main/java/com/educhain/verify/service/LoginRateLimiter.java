package com.educhain.verify.service;

import com.educhain.verify.exception.RateLimitExceededException;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class LoginRateLimiter {
    private static final int MAX_FAILURES = 5;
    private static final Duration WINDOW = Duration.ofMinutes(5);
    private final Map<String, AttemptWindow> failures = new ConcurrentHashMap<>();

    public void check(String clientIp, String email) {
        checkKey(ipKey(clientIp));
        checkKey(emailKey(email));
    }

    private void checkKey(String key) {
        AttemptWindow window = failures.get(key);
        if (window == null) return;
        Instant now = Instant.now();
        if (!now.isBefore(window.startedAt().plus(WINDOW))) {
            failures.remove(key, window);
            return;
        }
        if (window.count() >= MAX_FAILURES) {
            throw new RateLimitExceededException("Qua nhieu lan dang nhap sai. Vui long thu lai sau 5 phut.");
        }
    }

    public void recordFailure(String clientIp, String email) {
        recordFailure(ipKey(clientIp));
        recordFailure(emailKey(email));
    }

    private void recordFailure(String key) {
        Instant now = Instant.now();
        failures.compute(key, (ignored, current) -> {
            if (current == null || !now.isBefore(current.startedAt().plus(WINDOW))) {
                return new AttemptWindow(now, 1);
            }
            return new AttemptWindow(current.startedAt(), current.count() + 1);
        });
    }

    public void clear(String clientIp, String email) {
        failures.remove(ipKey(clientIp));
        failures.remove(emailKey(email));
    }

    private String ipKey(String clientIp) {
        String ip = clientIp == null || clientIp.isBlank() ? "unknown" : clientIp.trim();
        return "ip:" + ip;
    }

    private String emailKey(String email) {
        String identity = email == null ? "" : email.trim().toLowerCase();
        return "email:" + identity;
    }

    private record AttemptWindow(Instant startedAt, int count) {}
}
