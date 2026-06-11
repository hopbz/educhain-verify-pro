package com.educhain.verify.service;

import com.educhain.verify.dto.CertificateDtos.IssueCertificateRequest;
import com.educhain.verify.entity.Student;
import com.educhain.verify.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class StudentResolverService {
    private final StudentRepository studentRepository;
    private final StudentCreatorService studentCreatorService;

    @Transactional(readOnly = true)
    public Student resolve(IssueCertificateRequest request) {
        if (request.studentId() != null) {
            Student student = studentRepository.findById(request.studentId())
                    .orElseThrow(() -> new IllegalArgumentException("Khong tim thay sinh vien."));
            validateIdentity(student, request);
            return student;
        }

        String code = request.studentCode().trim();
        Student existing = studentRepository.findByStudentCode(code).orElse(null);
        if (existing != null) {
            validateIdentity(existing, request);
            return existing;
        }

        try {
            return studentCreatorService.create(request, code);
        } catch (DataIntegrityViolationException conflict) {
            Student student = studentRepository.findByStudentCode(code)
                    .orElseThrow(() -> new IllegalStateException("Xung dot khi tao sinh vien.", conflict));
            validateIdentity(student, request);
            return student;
        }
    }

    private void validateIdentity(Student student, IssueCertificateRequest request) {
        if (!normalizeName(student.getFullName()).equals(normalizeName(request.studentName()))
                || !normalizeEmail(student.getEmail()).equals(normalizeEmail(request.studentEmail()))) {
            throw new IllegalArgumentException("Ma sinh vien da ton tai nhung ho ten hoac email khong khop.");
        }
        if (!student.getStudentCode().equals(request.studentCode().trim())) {
            throw new IllegalArgumentException("Ma sinh vien khong khop voi ho so da chon.");
        }
    }

    private String normalizeName(String value) {
        return value == null ? "" : value.trim().replaceAll("\\s+", " ").toLowerCase();
    }

    private String normalizeEmail(String value) {
        return value == null ? "" : value.trim().toLowerCase();
    }
}
