package com.educhain.verify.service;

import com.educhain.verify.config.AppProperties;
import com.educhain.verify.domain.CertificateStatus;
import com.educhain.verify.domain.Role;
import com.educhain.verify.domain.VerificationResult;
import com.educhain.verify.dto.CertificateDtos.*;
import com.educhain.verify.dto.StudentDtos.StudentResponse;
import com.educhain.verify.dto.CertificateStatsAggregate;
import com.educhain.verify.entity.Certificate;
import com.educhain.verify.entity.Student;
import com.educhain.verify.entity.UserAccount;
import com.educhain.verify.entity.VerificationLog;
import com.educhain.verify.repository.CertificateRepository;
import com.educhain.verify.repository.StudentRepository;
import com.educhain.verify.repository.UserAccountRepository;
import com.educhain.verify.repository.VerificationLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class CertificateService {
    private final CertificateRepository certificateRepository;
    private final StudentRepository studentRepository;
    private final UserAccountRepository userAccountRepository;
    private final VerificationLogRepository verificationLogRepository;
    private final VerificationAuditService verificationAuditService;
    private final StudentResolverService studentResolverService;
    private final CertificateHashService hashService;
    private final IpfsService ipfsService;
    private final BlockchainService blockchainService;
    private final AppProperties appProperties;

    @Transactional
    public CertificateResponse issue(IssueCertificateRequest request) {
        UserAccount issuer = currentUser();
        validateIssueRequest(request);
        Student student = studentResolverService.resolve(request);
        String uid = "EDU-" + LocalDate.now().getYear() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String certHash = hashService.hashIssuePayload(uid, student, request.title(), request.courseName(), request.grade(), request.issuedDate(), request.expiresDate());

        Map<String, Object> metadata = new LinkedHashMap<>();
        metadata.put("name", request.title());
        metadata.put("description", request.description());
        metadata.put("certificateUid", uid);
        metadata.put("student", Map.of(
                "studentCode", student.getStudentCode(),
                "fullName", student.getFullName(),
                "email", student.getEmail(),
                "major", student.getMajor() == null ? "" : student.getMajor(),
                "wallet", student.getWalletAddress() == null ? "" : student.getWalletAddress()
        ));
        metadata.put("issuer", Map.of("name", issuer.getFullName(), "email", issuer.getEmail()));
        metadata.put("courseName", request.courseName());
        metadata.put("grade", request.grade());
        metadata.put("issuedDate", request.issuedDate().toString());
        metadata.put("expiresDate", request.expiresDate() == null ? "" : request.expiresDate().toString());
        metadata.put("hash", certHash);

        IpfsService.IpfsResult ipfs = ipfsService.pinMetadata(metadata);
        BlockchainService.BlockchainIssueResult chain = blockchainService.issueCertificate(uid, student.getWalletAddress(), certHash, ipfs.uri());
        String verifyUrl = normalizeBaseUrl(appProperties.getPublicVerifyBaseUrl()) + "/verify/" + uid;

        Certificate certificate = Certificate.builder()
                .certificateUid(uid)
                .student(student)
                .issuer(issuer)
                .title(request.title())
                .courseName(request.courseName())
                .description(request.description())
                .grade(request.grade())
                .issuedDate(request.issuedDate())
                .expiresDate(request.expiresDate())
                .certificateHash(chain.onChainHash())
                .ipfsCid(ipfs.cid())
                .metadataUri(ipfs.uri())
                .qrVerifyUrl(verifyUrl)
                .blockchainTxHash(chain.txHash())
                .tokenId(chain.tokenId())
                .status(CertificateStatus.ACTIVE)
                .build();
        try {
            return toResponse(certificateRepository.saveAndFlush(certificate));
        } catch (DataAccessException databaseFailure) {
            if (!chain.localMode()) {
                try {
                    blockchainService.revokeCertificate(uid, "Automatic compensation after database persistence failure");
                } catch (Exception compensationFailure) {
                    log.error("CRITICAL: on-chain certificate {} exists but DB save and compensation both failed", uid, compensationFailure);
                }
            }
            throw databaseFailure;
        }
    }

    @Transactional(readOnly = true)
    public CertificateListResponse list(int page, int size, String query, CertificateStatus status,
                                        String student, LocalDate issuedFrom, LocalDate issuedTo) {
        if (page < 0) throw new IllegalArgumentException("Trang không hợp lệ.");
        int safeSize = Math.min(Math.max(size, 1), 100);
        Specification<Certificate> filters = Specification.where(null);
        if (query != null && !query.isBlank()) {
            String keyword = "%" + query.trim().toLowerCase() + "%";
            filters = filters.and((root, ignored, cb) -> cb.or(
                    cb.like(cb.lower(root.get("certificateUid")), keyword),
                    cb.like(cb.lower(root.get("title")), keyword)
            ));
        }
        if (status != null) {
            filters = filters.and((root, ignored, cb) -> cb.equal(root.get("status"), status));
        }
        if (student != null && !student.isBlank()) {
            String keyword = "%" + student.trim().toLowerCase() + "%";
            filters = filters.and((root, ignored, cb) -> cb.or(
                    cb.like(cb.lower(root.join("student").get("fullName")), keyword),
                    cb.like(cb.lower(root.join("student").get("studentCode")), keyword)
            ));
        }
        if (issuedFrom != null) {
            filters = filters.and((root, ignored, cb) -> cb.greaterThanOrEqualTo(root.get("issuedDate"), issuedFrom));
        }
        if (issuedTo != null) {
            filters = filters.and((root, ignored, cb) -> cb.lessThanOrEqualTo(root.get("issuedDate"), issuedTo));
        }
        Page<Certificate> certificates = certificateRepository.findAll(
                filters,
                PageRequest.of(page, safeSize, Sort.by(Sort.Direction.DESC, "createdAt"))
        );
        return new CertificateListResponse(
                certificates.getContent().stream().map(this::toResponse).toList(),
                certificates.getNumber(),
                certificates.getSize(),
                certificates.getTotalElements(),
                certificates.getTotalPages(),
                certificates.isLast()
        );
    }

    @Transactional(readOnly = true)
    public CertificateResponse get(String uid) {
        validateUid(uid);
        return certificateRepository.findWithRelationsByCertificateUid(uid)
                .map(this::toResponse)
                .orElseThrow(() -> new IllegalArgumentException("Certificate not found"));
    }

    @Transactional
    public CertificateResponse revoke(String uid, RevokeRequest request) {
        validateUid(uid);
        Certificate certificate = certificateRepository.findWithRelationsByCertificateUid(uid)
                .orElseThrow(() -> new IllegalArgumentException("Certificate not found"));
        if (certificate.getStatus() == CertificateStatus.REVOKED) {
            throw new IllegalArgumentException("Chứng chỉ đã được thu hồi trước đó.");
        }
        UserAccount actor = currentUser();
        if (actor.getRole() != Role.ADMIN && !certificate.getIssuer().getId().equals(actor.getId())) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "Issuer chi duoc thu hoi chung chi do chinh minh cap."
            );
        }
        blockchainService.revokeCertificate(uid, request.reason());
        certificate.setStatus(CertificateStatus.REVOKED);
        certificate.setRevokeReason(request.reason());
        certificate.setRevokedAt(Instant.now());
        return toResponse(certificateRepository.save(certificate));
    }

    @Transactional
    public PublicVerifyResponse verify(String uid, String ip, String userAgent) {
        validateUid(uid);
        Certificate certificate = certificateRepository.findWithRelationsByCertificateUid(uid).orElse(null);
        Instant verifiedAt = Instant.now();
        if (certificate == null) {
            verificationAuditService.record(uid, VerificationResult.NOT_FOUND, ip, userAgent);
            return new PublicVerifyResponse(uid, null, null, null, null, null, null,
                    VerificationResult.NOT_FOUND, "Không tìm thấy chứng chỉ trên hệ thống.", verifiedAt);
        }
        String recomputed = hashService.hashCertificate(certificate);
        VerificationResult result;
        String message;
        if (certificate.getStatus() == CertificateStatus.REVOKED) {
            result = VerificationResult.REVOKED;
            message = "Chứng chỉ đã bị thu hồi. Lý do: " + certificate.getRevokeReason();
        } else if (certificate.getExpiresDate() != null && certificate.getExpiresDate().isBefore(LocalDate.now())) {
            result = VerificationResult.EXPIRED;
            message = "Chứng chỉ đã hết hạn.";
        } else if (!blockchainService.isHashSameOnChain(uid, recomputed, certificate.getCertificateHash())) {
            result = VerificationResult.TAMPERED;
            message = "Dữ liệu chứng chỉ không khớp với dấu vân tay đã ghi nhận.";
        } else {
            result = VerificationResult.VALID;
            message = "Chứng chỉ hợp lệ, dữ liệu trùng khớp với dấu vân tay đã ghi nhận.";
        }
        verificationAuditService.record(uid, result, ip, userAgent);
        return new PublicVerifyResponse(
                certificate.getCertificateUid(),
                certificate.getStudent().getFullName(),
                certificate.getTitle(),
                certificate.getCourseName(),
                certificate.getIssuer().getFullName(),
                certificate.getIssuedDate(),
                certificate.getExpiresDate(),
                result,
                message,
                verifiedAt
        );
    }

    @Transactional(readOnly = true)
    public DashboardStats stats() {
        Instant todayStart = LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant();
        CertificateStatsAggregate aggregate = certificateRepository.summarize(todayStart);
        return new DashboardStats(
                aggregate.totalCertificates(),
                aggregate.activeCertificates(),
                aggregate.revokedCertificates(),
                aggregate.todayIssued(),
                studentRepository.count(),
                verificationLogRepository.count()
        );
    }

    private CertificateResponse toResponse(Certificate c) {
        Student s = c.getStudent();
        StudentResponse student = new StudentResponse(s.getId(), s.getStudentCode(), s.getFullName(), s.getEmail(), s.getMajor(), s.getWalletAddress());
        return new CertificateResponse(c.getId(), c.getCertificateUid(), c.getTitle(), c.getCourseName(), c.getDescription(), c.getGrade(), c.getIssuedDate(), c.getExpiresDate(), c.getStatus(), c.getCertificateHash(), c.getIpfsCid(), c.getMetadataUri(), c.getQrVerifyUrl(), c.getBlockchainTxHash(), c.getTokenId(), student, c.getIssuer().getFullName(), c.getCreatedAt());
    }

    private void validateIssueRequest(IssueCertificateRequest request) {
        if (request.expiresDate() != null && request.expiresDate().isBefore(request.issuedDate())) {
            throw new IllegalArgumentException("Ngày hết hạn phải bằng hoặc sau ngày cấp.");
        }
        if (request.issuedDate().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Ngày cấp không được nằm trong tương lai.");
        }
    }

    private void validateUid(String uid) {
        if (uid == null || !uid.matches("^EDU-[0-9]{4}-[A-Z0-9]{8}$")) {
            throw new IllegalArgumentException("UID chứng chỉ không đúng định dạng.");
        }
    }

    private UserAccount currentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userAccountRepository.findByEmail(email).orElseThrow(() -> new IllegalStateException("Current user not found"));
    }

    private String normalizeBaseUrl(String url) {
        if (url == null || url.isBlank()) return "http://localhost:3000";
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }
}
