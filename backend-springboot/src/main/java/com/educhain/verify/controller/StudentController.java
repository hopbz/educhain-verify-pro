package com.educhain.verify.controller;

import com.educhain.verify.dto.StudentDtos.CreateStudentRequest;
import com.educhain.verify.dto.StudentDtos.StudentResponse;
import com.educhain.verify.dto.StudentDtos.StudentListResponse;
import com.educhain.verify.service.StudentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
public class StudentController {
    private final StudentService studentService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','ISSUER')")
    public StudentListResponse list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return studentService.list(page, size);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','ISSUER')")
    public StudentResponse create(@Valid @RequestBody CreateStudentRequest request) {
        return studentService.toResponse(studentService.create(request));
    }
}
