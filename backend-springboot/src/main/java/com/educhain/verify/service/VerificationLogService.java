package com.educhain.verify.service;

import com.educhain.verify.dto.VerificationDtos.VerificationLogResponse;
import com.educhain.verify.repository.VerificationLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class VerificationLogService {
    private final VerificationLogRepository verificationLogRepository;

    @Transactional(readOnly = true)
    public List<VerificationLogResponse> recent() {
        return verificationLogRepository.findTop50ByOrderByVerifiedAtDesc().stream()
                .map(log -> new VerificationLogResponse(
                        log.getId(),
                        log.getCertificateUid(),
                        log.getResult(),
                        log.getVerifierIp(),
                        log.getVerifiedAt()
                ))
                .toList();
    }
}
