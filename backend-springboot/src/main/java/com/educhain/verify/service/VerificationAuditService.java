package com.educhain.verify.service;

import com.educhain.verify.domain.VerificationResult;
import com.educhain.verify.entity.VerificationLog;
import com.educhain.verify.repository.VerificationLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class VerificationAuditService {
    private final VerificationLogRepository verificationLogRepository;

    @Async
    public void record(String uid, VerificationResult result, String ip, String userAgent) {
        try {
            verificationLogRepository.save(VerificationLog.builder()
                    .certificateUid(uid)
                    .result(result)
                    .verifierIp(ip)
                    .userAgent(userAgent)
                    .build());
        } catch (Exception e) {
            log.error("Failed to persist verification audit uid={} result={}", uid, result, e);
        }
    }
}
