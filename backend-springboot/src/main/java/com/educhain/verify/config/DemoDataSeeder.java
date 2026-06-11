package com.educhain.verify.config;

import com.educhain.verify.domain.CertificateStatus;
import com.educhain.verify.domain.Role;
import com.educhain.verify.domain.VerificationResult;
import com.educhain.verify.entity.Certificate;
import com.educhain.verify.entity.Student;
import com.educhain.verify.entity.UserAccount;
import com.educhain.verify.entity.VerificationLog;
import com.educhain.verify.repository.CertificateRepository;
import com.educhain.verify.repository.StudentRepository;
import com.educhain.verify.repository.UserAccountRepository;
import com.educhain.verify.repository.VerificationLogRepository;
import com.educhain.verify.service.CertificateHashService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.demo-data-enabled", havingValue = "true")
public class DemoDataSeeder implements ApplicationRunner {
    private final UserAccountRepository userAccountRepository;
    private final StudentRepository studentRepository;
    private final CertificateRepository certificateRepository;
    private final VerificationLogRepository verificationLogRepository;
    private final CertificateHashService hashService;
    private final PasswordEncoder passwordEncoder;
    private final AppProperties appProperties;

    @Value("${app.demo-password:123456}")
    private String demoPassword;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        createUser("Quản trị EduChain", "admin@educhain.local", Role.ADMIN);
        UserAccount issuer = createUser("Phòng Đào tạo", "issuer@educhain.local", Role.ISSUER);
        createUser("Nguyễn Minh Anh", "student@educhain.local", Role.STUDENT);
        createUser("Đơn vị xác minh", "verifier@educhain.local", Role.VERIFIER);

        Student minhAnh = createStudent("SV2026001", "Nguyễn Minh Anh", "minhanh@educhain.local", "Công nghệ thông tin", null);
        Student giaHuy = createStudent("SV2026002", "Trần Gia Huy", "giahuy@educhain.local", "Kỹ thuật phần mềm", null);
        Student khanhLinh = createStudent("SV2026003", "Lê Khánh Linh", "khanhlinh@educhain.local", "Hệ thống thông tin", null);

        createCertificate("EDU-2026-A1B2C3D4", minhAnh, issuer, "Blockchain Developer Certificate",
                "Phát triển ứng dụng Blockchain", "Hoàn thành xuất sắc chương trình phát triển dApp và smart contract.", "A",
                LocalDate.of(2026, 5, 20), LocalDate.of(2029, 5, 20), CertificateStatus.ACTIVE, null, 1001L);
        createCertificate("EDU-2026-E5F6G7H8", giaHuy, issuer, "Smart Contract Fundamentals",
                "Nền tảng Smart Contract", "Nắm vững Solidity, kiểm thử và triển khai hợp đồng thông minh.", "A+",
                LocalDate.of(2026, 5, 28), null, CertificateStatus.ACTIVE, null, 1002L);
        createCertificate("EDU-2025-I9J0K1L2", khanhLinh, issuer, "Web3 Essentials",
                "Kiến thức nền tảng Web3", "Chứng chỉ mẫu phục vụ minh họa quy trình thu hồi.", "B+",
                LocalDate.of(2025, 11, 15), null, CertificateStatus.REVOKED, "Cấp nhầm thông tin khóa học", 1003L);

        if (verificationLogRepository.count() == 0) {
            verificationLogRepository.save(VerificationLog.builder()
                    .certificateUid("EDU-2026-A1B2C3D4").result(VerificationResult.VALID)
                    .verifierIp("127.0.0.1").userAgent("EduChain demo").verifiedAt(Instant.now().minusSeconds(5400)).build());
            verificationLogRepository.save(VerificationLog.builder()
                    .certificateUid("EDU-2026-E5F6G7H8").result(VerificationResult.VALID)
                    .verifierIp("127.0.0.1").userAgent("EduChain demo").verifiedAt(Instant.now().minusSeconds(2600)).build());
            verificationLogRepository.save(VerificationLog.builder()
                    .certificateUid("EDU-2025-I9J0K1L2").result(VerificationResult.REVOKED)
                    .verifierIp("127.0.0.1").userAgent("EduChain demo").verifiedAt(Instant.now().minusSeconds(900)).build());
        }
    }

    private UserAccount createUser(String fullName, String email, Role role) {
        return userAccountRepository.findByEmail(email).orElseGet(() -> userAccountRepository.save(UserAccount.builder()
                .fullName(fullName)
                .email(email)
                .passwordHash(passwordEncoder.encode(demoPassword))
                .role(role)
                .enabled(true)
                .build()));
    }

    private Student createStudent(String code, String name, String email, String major, String wallet) {
        return studentRepository.findByStudentCode(code)
                .map(existing -> {
                    existing.setWalletAddress(wallet);
                    return studentRepository.save(existing);
                })
                .orElseGet(() -> studentRepository.save(Student.builder()
                        .studentCode(code)
                        .fullName(name)
                        .email(email)
                        .major(major)
                        .walletAddress(wallet)
                        .build()));
    }

    private void createCertificate(
            String uid,
            Student student,
            UserAccount issuer,
            String title,
            String course,
            String description,
            String grade,
            LocalDate issuedDate,
            LocalDate expiresDate,
            CertificateStatus status,
            String revokeReason,
            Long tokenId
    ) {
        if (certificateRepository.existsByCertificateUid(uid)) return;
        String hash = hashService.hashIssuePayload(uid, student, title, course, grade, issuedDate, expiresDate);
        String verifyBase = appProperties.getPublicVerifyBaseUrl().replaceAll("/+$", "");
        certificateRepository.save(Certificate.builder()
                .certificateUid(uid)
                .student(student)
                .issuer(issuer)
                .title(title)
                .courseName(course)
                .description(description)
                .grade(grade)
                .issuedDate(issuedDate)
                .expiresDate(expiresDate)
                .certificateHash(hash)
                .metadataUri("local://demo/" + uid.toLowerCase())
                .qrVerifyUrl(verifyBase + "/verify/" + uid)
                .blockchainTxHash("demo-local-registry")
                .tokenId(tokenId)
                .status(status)
                .revokeReason(revokeReason)
                .revokedAt(status == CertificateStatus.REVOKED ? Instant.now().minusSeconds(86400) : null)
                .build());
    }
}
