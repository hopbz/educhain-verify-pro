package com.educhain.verify.entity;

import com.educhain.verify.domain.VerificationResult;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "verification_logs", indexes = {
        @Index(name = "idx_verification_cert_uid", columnList = "certificateUid"),
        @Index(name = "idx_verification_result", columnList = "result"),
        @Index(name = "idx_verification_verified_at", columnList = "verifiedAt"),
        @Index(name = "idx_verification_uid_verified_at", columnList = "certificateUid,verifiedAt")
})
public class VerificationLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String certificateUid;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private VerificationResult result;

    @Column(length = 80)
    private String verifierIp;

    @Column(length = 255)
    private String userAgent;

    @Column(nullable = false, updatable = false)
    private Instant verifiedAt;

    @PrePersist
    void prePersist() {
        if (verifiedAt == null) verifiedAt = Instant.now();
    }
}
