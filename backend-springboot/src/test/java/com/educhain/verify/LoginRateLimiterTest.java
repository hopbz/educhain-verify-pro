package com.educhain.verify;

import com.educhain.verify.exception.RateLimitExceededException;
import com.educhain.verify.service.LoginRateLimiter;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LoginRateLimiterTest {
    @Test
    void blocksAfterFiveFailedAttemptsForSameIpAndEmail() {
        LoginRateLimiter limiter = new LoginRateLimiter();
        for (int i = 0; i < 5; i++) {
            limiter.check("127.0.0.1", "user@example.org");
            limiter.recordFailure("127.0.0.1", "user@example.org");
        }

        assertThatThrownBy(() -> limiter.check("127.0.0.1", "user@example.org"))
                .isInstanceOf(RateLimitExceededException.class);
    }
}
