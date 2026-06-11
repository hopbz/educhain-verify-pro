package com.educhain.verify;

import com.educhain.verify.exception.RateLimitExceededException;
import com.educhain.verify.service.PublicVerifyRateLimiter;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PublicVerifyRateLimiterTest {
    @Test
    void limitsPublicVerificationToSixtyRequestsPerMinute() {
        PublicVerifyRateLimiter limiter = new PublicVerifyRateLimiter();
        for (int i = 0; i < 60; i++) {
            limiter.check("127.0.0.1");
        }

        assertThatThrownBy(() -> limiter.check("127.0.0.1"))
                .isInstanceOf(RateLimitExceededException.class);
    }
}
