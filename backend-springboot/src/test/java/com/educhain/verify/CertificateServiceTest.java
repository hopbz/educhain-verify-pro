package com.educhain.verify;

import com.educhain.verify.config.AppProperties;
import com.educhain.verify.domain.CertificateStatus;
import com.educhain.verify.domain.Role;
import com.educhain.verify.domain.VerificationResult;
import com.educhain.verify.dto.CertificateDtos.RevokeRequest;
import com.educhain.verify.entity.Certificate;
import com.educhain.verify.entity.Student;
import com.educhain.verify.entity.UserAccount;
import com.educhain.verify.repository.CertificateRepository;
import com.educhain.verify.repository.StudentRepository;
import com.educhain.verify.repository.UserAccountRepository;
import com.educhain.verify.repository.VerificationLogRepository;
import com.educhain.verify.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class CertificateServiceTest {
    private CertificateRepository certificateRepository;
    private BlockchainService blockchainService;
    private VerificationAuditService auditService;
    private CertificateService service;

    @BeforeEach
    void setUp() {
        certificateRepository = mock(CertificateRepository.class);
        blockchainService = mock(BlockchainService.class);
        auditService = mock(VerificationAuditService.class);
        service = new CertificateService(
                certificateRepository,
                mock(StudentRepository.class),
                mock(UserAccountRepository.class),
                mock(VerificationLogRepository.class),
                auditService,
                mock(StudentResolverService.class),
                new CertificateHashService(),
                mock(IpfsService.class),
                blockchainService,
                new AppProperties()
        );
    }

    @Test
    void revokeAlreadyRevokedCertificateDoesNotCallBlockchain() {
        Certificate certificate = certificate(CertificateStatus.REVOKED, "0x" + "0".repeat(64));
        when(certificateRepository.findWithRelationsByCertificateUid("EDU-2026-AB12CD34")).thenReturn(Optional.of(certificate));

        assertThatThrownBy(() -> service.revoke("EDU-2026-AB12CD34", new RevokeRequest("Duplicate request")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("đã được thu hồi");
        verifyNoInteractions(blockchainService);
    }

    @Test
    void tamperedCertificateReturnsTamperedWithoutExposingHashes() {
        Certificate certificate = certificate(CertificateStatus.ACTIVE, "0x" + "0".repeat(64));
        when(certificateRepository.findWithRelationsByCertificateUid("EDU-2026-AB12CD34")).thenReturn(Optional.of(certificate));
        when(blockchainService.isHashSameOnChain(anyString(), anyString(), anyString())).thenReturn(false);

        var response = service.verify("EDU-2026-AB12CD34", "127.0.0.1", "test");

        assertThat(response.result()).isEqualTo(VerificationResult.TAMPERED);
        assertThat(response.certificateUid()).isEqualTo("EDU-2026-AB12CD34");
        assertThat(response.studentName()).isEqualTo("Nguyen Van A");
        verify(auditService).record("EDU-2026-AB12CD34", VerificationResult.TAMPERED, "127.0.0.1", "test");
    }

    @Test
    void issuerCannotRevokeCertificateIssuedByAnotherIssuer() {
        UserAccountRepository users = mock(UserAccountRepository.class);
        UserAccount actor = UserAccount.builder()
                .id(99L).fullName("Other Issuer").email("other@example.org").role(Role.ISSUER).enabled(true).build();
        service = new CertificateService(
                certificateRepository,
                mock(StudentRepository.class),
                users,
                mock(VerificationLogRepository.class),
                auditService,
                mock(StudentResolverService.class),
                new CertificateHashService(),
                mock(IpfsService.class),
                blockchainService,
                new AppProperties()
        );
        Certificate certificate = certificate(CertificateStatus.ACTIVE, "0x" + "0".repeat(64));
        when(certificateRepository.findWithRelationsByCertificateUid("EDU-2026-AB12CD34")).thenReturn(Optional.of(certificate));
        when(users.findByEmail("other@example.org")).thenReturn(Optional.of(actor));
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("other@example.org", "n/a")
        );

        assertThatThrownBy(() -> service.revoke("EDU-2026-AB12CD34", new RevokeRequest("Invalid")))
                .isInstanceOf(org.springframework.security.access.AccessDeniedException.class);
        verifyNoInteractions(blockchainService);
        SecurityContextHolder.clearContext();
    }

    private Certificate certificate(CertificateStatus status, String storedHash) {
        Student student = Student.builder()
                .id(1L).studentCode("SV001").fullName("Nguyen Van A").email("student@example.org").build();
        UserAccount issuer = UserAccount.builder()
                .id(1L).fullName("Issuer").email("issuer@example.org").role(Role.ISSUER).enabled(true).build();
        return Certificate.builder()
                .id(1L)
                .certificateUid("EDU-2026-AB12CD34")
                .student(student)
                .issuer(issuer)
                .title("Certificate")
                .courseName("Blockchain")
                .grade("A")
                .issuedDate(LocalDate.of(2026, 6, 1))
                .certificateHash(storedHash)
                .status(status)
                .build();
    }
}
