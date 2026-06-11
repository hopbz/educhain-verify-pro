package com.educhain.verify.dto;

import com.educhain.verify.domain.CertificateStatus;
import com.educhain.verify.domain.VerificationResult;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.AssertTrue;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public class CertificateDtos {
    public record IssueCertificateRequest(
            Long studentId,
            @NotBlank @Size(max = 40) String studentCode,
            @NotBlank @Size(max = 120) String studentName,
            @NotBlank @Email @Size(max = 160) String studentEmail,
            @Size(max = 120) String studentMajor,
            @Pattern(regexp = "^(0x[0-9a-fA-F]{40})?$", message = "must be a valid Ethereum address") String studentWalletAddress,
            @NotBlank @Size(max = 180) String title,
            @NotBlank @Size(max = 180) String courseName,
            @Size(max = 5000) String description,
            @Size(max = 30) String grade,
            @NotNull LocalDate issuedDate,
            LocalDate expiresDate
    ) {
        @AssertTrue(message = "expiresDate must be on or after issuedDate")
        public boolean isDateRangeValid() {
            return issuedDate == null || expiresDate == null || !expiresDate.isBefore(issuedDate);
        }

        @AssertTrue(message = "issuedDate must not be in the future")
        public boolean isIssuedDateValid() {
            return issuedDate == null || !issuedDate.isAfter(LocalDate.now());
        }
    }

    public record CertificateResponse(
            Long id,
            String certificateUid,
            String title,
            String courseName,
            String description,
            String grade,
            LocalDate issuedDate,
            LocalDate expiresDate,
            CertificateStatus status,
            String certificateHash,
            String ipfsCid,
            String metadataUri,
            String qrVerifyUrl,
            String blockchainTxHash,
            Long tokenId,
            StudentDtos.StudentResponse student,
            String issuerName,
            Instant createdAt
    ) {}

    public record PublicVerifyResponse(
            String certificateUid,
            String studentName,
            String title,
            String courseName,
            String issuerName,
            LocalDate issuedDate,
            LocalDate expiresDate,
            VerificationResult result,
            String message,
            Instant verifiedAt
    ) {}

    public record RevokeRequest(@NotBlank @Size(max = 2000) String reason) {}

    public record DashboardStats(long totalCertificates, long activeCertificates, long revokedCertificates, long todayIssued, long totalStudents, long totalVerifications) {}

    public record CertificateListResponse(
            List<CertificateResponse> items,
            int page,
            int size,
            long totalElements,
            int totalPages,
            boolean last
    ) {}
}
