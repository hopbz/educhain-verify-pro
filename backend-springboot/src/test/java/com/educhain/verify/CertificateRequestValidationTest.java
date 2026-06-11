package com.educhain.verify;

import com.educhain.verify.dto.CertificateDtos.IssueCertificateRequest;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class CertificateRequestValidationTest {
    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void futureIssueDateIsRejected() {
        IssueCertificateRequest request = request(LocalDate.now().plusDays(1), null, "Valid title");
        assertThat(validator.validate(request)).anyMatch(error -> error.getPropertyPath().toString().equals("issuedDateValid"));
    }

    @Test
    void expiryBeforeIssueDateIsRejected() {
        LocalDate issued = LocalDate.now();
        IssueCertificateRequest request = request(issued, issued.minusDays(1), "Valid title");
        assertThat(validator.validate(request)).anyMatch(error -> error.getPropertyPath().toString().equals("dateRangeValid"));
    }

    @Test
    void oversizedTitleIsRejectedBeforeDatabase() {
        IssueCertificateRequest request = request(LocalDate.now(), null, "x".repeat(181));
        assertThat(validator.validate(request)).anyMatch(error -> error.getPropertyPath().toString().equals("title"));
    }

    @Test
    void missingStudentCodeIsRejected() {
        IssueCertificateRequest request = new IssueCertificateRequest(
                null, "", "Nguyen Van A", "student@example.org", "IT", "",
                "Certificate", "Blockchain", null, "A", LocalDate.now(), null
        );
        assertThat(validator.validate(request)).anyMatch(error -> error.getPropertyPath().toString().equals("studentCode"));
    }

    private IssueCertificateRequest request(LocalDate issued, LocalDate expires, String title) {
        return new IssueCertificateRequest(
                null, "SV001", "Nguyen Van A", "student@example.org", "IT", "",
                title, "Blockchain", "Description", "A", issued, expires
        );
    }
}
