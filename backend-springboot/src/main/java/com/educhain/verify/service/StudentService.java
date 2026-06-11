package com.educhain.verify.service;

import com.educhain.verify.dto.StudentDtos.CreateStudentRequest;
import com.educhain.verify.dto.StudentDtos.StudentResponse;
import com.educhain.verify.dto.StudentDtos.StudentListResponse;
import com.educhain.verify.entity.Student;
import com.educhain.verify.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

@Service
@RequiredArgsConstructor
public class StudentService {
    private final StudentRepository studentRepository;

    @Transactional
    public Student create(CreateStudentRequest request) {
        studentRepository.findByStudentCode(request.studentCode()).ifPresent(existing -> {
            throw new IllegalArgumentException("Student code already exists");
        });
        Student student = Student.builder()
                .studentCode(request.studentCode())
                .fullName(request.fullName())
                .email(request.email())
                .major(request.major())
                .walletAddress(request.walletAddress())
                .build();
        return studentRepository.save(student);
    }

    @Transactional(readOnly = true)
    public StudentListResponse list(int page, int size) {
        if (page < 0) throw new IllegalArgumentException("Trang khong hop le.");
        int safeSize = Math.min(Math.max(size, 1), 100);
        Page<Student> students = studentRepository.findAll(
                PageRequest.of(page, safeSize, Sort.by(Sort.Direction.DESC, "createdAt"))
        );
        return new StudentListResponse(
                students.getContent().stream().map(this::toResponse).toList(),
                students.getNumber(),
                students.getSize(),
                students.getTotalElements(),
                students.getTotalPages(),
                students.isLast()
        );
    }

    public StudentResponse toResponse(Student student) {
        return new StudentResponse(student.getId(), student.getStudentCode(), student.getFullName(), student.getEmail(), student.getMajor(), student.getWalletAddress());
    }
}
