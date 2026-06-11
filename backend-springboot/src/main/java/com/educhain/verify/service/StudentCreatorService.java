package com.educhain.verify.service;

import com.educhain.verify.dto.CertificateDtos.IssueCertificateRequest;
import com.educhain.verify.entity.Student;
import com.educhain.verify.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class StudentCreatorService {
    private final StudentRepository studentRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public Student create(IssueCertificateRequest request, String code) {
        return studentRepository.saveAndFlush(Student.builder()
                .studentCode(code)
                .fullName(request.studentName().trim())
                .email(request.studentEmail().trim().toLowerCase())
                .major(blankToNull(request.studentMajor()))
                .walletAddress(blankToNull(request.studentWalletAddress()))
                .build());
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
