package com.educhain.verify;

import com.educhain.verify.entity.Student;
import com.educhain.verify.service.CertificateHashService;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class CertificateHashServiceTest {
    @Test
    void samePayloadProducesSameHash() {
        CertificateHashService service = new CertificateHashService();
        Student s = Student.builder().studentCode("STUDENT-001").fullName("Nguyen Van A").email("student@example.org").build();
        String h1 = service.hashIssuePayload("EDU-1", s, "Blockchain Certificate", "Blockchain", "A", LocalDate.of(2026, 6, 1), null);
        String h2 = service.hashIssuePayload("EDU-1", s, "Blockchain Certificate", "Blockchain", "A", LocalDate.of(2026, 6, 1), null);
        assertThat(h1).isEqualTo(h2).startsWith("0x").hasSize(66);
    }

    @Test
    void pipeCharactersCannotCreateCanonicalCollision() {
        CertificateHashService service = new CertificateHashService();
        Student first = Student.builder().studentCode("B").fullName("C").email("student@example.org").build();
        Student second = Student.builder().studentCode("A|B").fullName("C").email("student@example.org").build();

        String firstHash = service.hashIssuePayload("A|A", first, "Certificate", "Course", "A", LocalDate.of(2026, 6, 1), null);
        String secondHash = service.hashIssuePayload("A", second, "Certificate", "Course", "A", LocalDate.of(2026, 6, 1), null);

        assertThat(firstHash).isNotEqualTo(secondHash);
    }
}
