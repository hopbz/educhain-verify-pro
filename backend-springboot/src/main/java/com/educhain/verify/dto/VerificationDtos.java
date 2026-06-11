package com.educhain.verify.dto;

import com.educhain.verify.domain.VerificationResult;

import java.time.Instant;

public class VerificationDtos {
    public record VerificationLogResponse(
            Long id,
            String certificateUid,
            VerificationResult result,
            String verifierIp,
            Instant verifiedAt
    ) {}
}
