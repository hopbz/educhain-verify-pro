package com.educhain.verify.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

public class StudentDtos {
    public record CreateStudentRequest(
            @NotBlank @Size(max = 40) String studentCode,
            @NotBlank @Size(max = 120) String fullName,
            @Email @NotBlank @Size(max = 160) String email,
            @Size(max = 120) String major,
            @Pattern(regexp = "^(0x[0-9a-fA-F]{40})?$", message = "must be a valid Ethereum address") String walletAddress
    ) {}

    public record StudentResponse(
            Long id,
            String studentCode,
            String fullName,
            String email,
            String major,
            String walletAddress
    ) {}

    public record StudentListResponse(
            List<StudentResponse> items,
            int page,
            int size,
            long totalElements,
            int totalPages,
            boolean last
    ) {}
}
