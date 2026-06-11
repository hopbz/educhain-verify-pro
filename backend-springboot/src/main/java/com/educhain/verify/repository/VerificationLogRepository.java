package com.educhain.verify.repository;

import com.educhain.verify.entity.VerificationLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VerificationLogRepository extends JpaRepository<VerificationLog, Long> {
    long countByCertificateUid(String certificateUid);
    List<VerificationLog> findTop50ByOrderByVerifiedAtDesc();
}
