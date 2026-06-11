package com.educhain.verify.entity;

import com.educhain.verify.domain.CertificateStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.time.LocalDate;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "certificates", indexes = {
        @Index(name = "idx_certificate_uid", columnList = "certificateUid", unique = true),
        @Index(name = "idx_certificate_hash", columnList = "certificateHash"),
        @Index(name = "idx_certificate_status", columnList = "status")
})
public class Certificate {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 80)
    private String certificateUid;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private UserAccount issuer;

    @Column(nullable = false, length = 180)
    private String title;

    @Column(nullable = false, length = 180)
    private String courseName;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(length = 30)
    private String grade;

    @Column(nullable = false)
    private LocalDate issuedDate;

    private LocalDate expiresDate;

    @Column(nullable = false, length = 90)
    private String certificateHash;

    @Column(length = 160)
    private String ipfsCid;

    @Column(length = 300)
    private String metadataUri;

    @Column(length = 300)
    private String qrVerifyUrl;

    @Column(length = 90)
    private String blockchainTxHash;

    private Long tokenId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private CertificateStatus status;

    @Column(columnDefinition = "TEXT")
    private String revokeReason;

    private Instant revokedAt;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    private Instant updatedAt;

    @PrePersist
    void prePersist() {
        if (createdAt == null) createdAt = Instant.now();
        if (updatedAt == null) updatedAt = Instant.now();
    }

    @PreUpdate
    void preUpdate() {
        updatedAt = Instant.now();
    }
}
