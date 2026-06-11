package com.educhain.verify.controller;

import com.educhain.verify.dto.VerificationDtos.VerificationLogResponse;
import com.educhain.verify.service.VerificationLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/verifications")
@RequiredArgsConstructor
public class VerificationLogController {
    private final VerificationLogService verificationLogService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','ISSUER')")
    public List<VerificationLogResponse> recent() {
        return verificationLogService.recent();
    }
}
