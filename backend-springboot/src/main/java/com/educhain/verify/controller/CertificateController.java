package com.educhain.verify.controller;

import com.educhain.verify.dto.CertificateDtos.*;
import com.educhain.verify.domain.CertificateStatus;
import com.educhain.verify.service.CertificateService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/certificates")
@RequiredArgsConstructor
public class CertificateController {
    private final CertificateService certificateService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','ISSUER')")
    public CertificateListResponse list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String query,
            @RequestParam(required = false) CertificateStatus status,
            @RequestParam(required = false) String student,
            @RequestParam(required = false) LocalDate issuedFrom,
            @RequestParam(required = false) LocalDate issuedTo
    ) {
        return certificateService.list(page, size, query, status, student, issuedFrom, issuedTo);
    }

    @GetMapping("/{uid}")
    @PreAuthorize("hasAnyRole('ADMIN','ISSUER')")
    public CertificateResponse get(@PathVariable String uid) {
        return certificateService.get(uid);
    }

    @PostMapping("/issue")
    @PreAuthorize("hasAnyRole('ADMIN','ISSUER')")
    public CertificateResponse issue(@Valid @RequestBody IssueCertificateRequest request) {
        return certificateService.issue(request);
    }

    @PatchMapping("/{uid}/revoke")
    @PreAuthorize("hasAnyRole('ADMIN','ISSUER')")
    public CertificateResponse revoke(@PathVariable String uid, @Valid @RequestBody RevokeRequest request) {
        return certificateService.revoke(uid, request);
    }

    @GetMapping("/stats")
    @PreAuthorize("hasAnyRole('ADMIN','ISSUER')")
    public DashboardStats stats() {
        return certificateService.stats();
    }
}
