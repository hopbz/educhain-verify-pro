package com.educhain.verify;

import com.educhain.verify.controller.CertificateController;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.prepost.PreAuthorize;

import static org.assertj.core.api.Assertions.assertThat;

class CertificateAuthorizationTest {
    @Test
    void verifierIsNotAllowedToListCertificates() throws Exception {
        PreAuthorize rule = CertificateController.class
                .getMethod("list", int.class, int.class, String.class,
                        com.educhain.verify.domain.CertificateStatus.class, String.class,
                        java.time.LocalDate.class, java.time.LocalDate.class)
                .getAnnotation(PreAuthorize.class);

        assertThat(rule.value()).contains("ADMIN", "ISSUER").doesNotContain("VERIFIER");
    }
}
