package com.educhain.verify.controller;

import com.educhain.verify.dto.CertificateDtos.PublicVerifyResponse;
import com.educhain.verify.service.PublicVerifyRateLimiter;
import com.educhain.verify.service.CertificateService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/public")
@RequiredArgsConstructor
public class PublicVerificationController {
    private final CertificateService certificateService;
    private final PublicVerifyRateLimiter rateLimiter;

    @GetMapping("/verify/{uid}")
    public PublicVerifyResponse verify(@PathVariable String uid, HttpServletRequest request) {
        String clientIp = request.getRemoteAddr();
        rateLimiter.check(clientIp);
        return certificateService.verify(uid, clientIp, request.getHeader("User-Agent"));
    }
}
