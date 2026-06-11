package com.educhain.verify.repository;

import com.educhain.verify.entity.Certificate;
import com.educhain.verify.dto.CertificateStatsAggregate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface CertificateRepository extends JpaRepository<Certificate, Long>, JpaSpecificationExecutor<Certificate> {
    boolean existsByCertificateUid(String certificateUid);
    @Override
    @EntityGraph(attributePaths = {"student", "issuer"})
    Page<Certificate> findAll(Pageable pageable);

    @Override
    @EntityGraph(attributePaths = {"student", "issuer"})
    Page<Certificate> findAll(org.springframework.data.jpa.domain.Specification<Certificate> specification, Pageable pageable);

    @EntityGraph(attributePaths = {"student", "issuer"})
    Optional<Certificate> findWithRelationsByCertificateUid(String certificateUid);

    @Query("""
            select new com.educhain.verify.dto.CertificateStatsAggregate(
                count(c),
                coalesce(sum(case when c.status = com.educhain.verify.domain.CertificateStatus.ACTIVE then 1 else 0 end), 0),
                coalesce(sum(case when c.status = com.educhain.verify.domain.CertificateStatus.REVOKED then 1 else 0 end), 0),
                coalesce(sum(case when c.createdAt >= :from then 1 else 0 end), 0)
            )
            from Certificate c
            """)
    CertificateStatsAggregate summarize(java.time.Instant from);
}
