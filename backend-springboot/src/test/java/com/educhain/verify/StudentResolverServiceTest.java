package com.educhain.verify;

import com.educhain.verify.dto.CertificateDtos.IssueCertificateRequest;
import com.educhain.verify.entity.Student;
import com.educhain.verify.repository.StudentRepository;
import com.educhain.verify.service.StudentCreatorService;
import com.educhain.verify.service.StudentResolverService;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class StudentResolverServiceTest {
    @Test
    void concurrentInsertConflictReloadsExistingStudent() {
        StudentRepository repository = mock(StudentRepository.class);
        StudentCreatorService creator = mock(StudentCreatorService.class);
        Student existing = Student.builder().id(10L).studentCode("SV001").fullName("New Student").email("new@example.org").build();
        IssueCertificateRequest request = new IssueCertificateRequest(
                null, "SV001", "New Student", "new@example.org", "IT", "",
                "Certificate", "Course", null, "A", LocalDate.now(), null
        );

        when(repository.findByStudentCode("SV001")).thenReturn(Optional.empty(), Optional.of(existing));
        when(creator.create(request, "SV001")).thenThrow(new DataIntegrityViolationException("duplicate"));

        Student result = new StudentResolverService(repository, creator).resolve(request);

        assertThat(result.getId()).isEqualTo(10L);
        verify(creator).create(request, "SV001");
    }

    @Test
    void existingStudentCodeWithDifferentIdentityIsRejected() {
        StudentRepository repository = mock(StudentRepository.class);
        Student existing = Student.builder().id(10L).studentCode("SV001")
                .fullName("Existing Student").email("existing@example.org").build();
        IssueCertificateRequest request = new IssueCertificateRequest(
                null, "SV001", "Another Student", "another@example.org", "IT", "",
                "Certificate", "Course", null, "A", LocalDate.now(), null
        );
        when(repository.findByStudentCode("SV001")).thenReturn(Optional.of(existing));

        org.assertj.core.api.Assertions.assertThatThrownBy(
                () -> new StudentResolverService(repository, mock(StudentCreatorService.class)).resolve(request)
        ).isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("khong khop");
    }
}
