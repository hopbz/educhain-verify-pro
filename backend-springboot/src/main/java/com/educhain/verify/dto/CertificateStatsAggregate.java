package com.educhain.verify.dto;

public record CertificateStatsAggregate(
        long totalCertificates,
        long activeCertificates,
        long revokedCertificates,
        long todayIssued
) {}
