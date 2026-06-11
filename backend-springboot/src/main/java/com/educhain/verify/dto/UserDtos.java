package com.educhain.verify.dto;

import com.educhain.verify.domain.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;

import java.time.Instant;

public class UserDtos {
    public record CreateUserRequest(
            @NotBlank String fullName,
            @Email @NotBlank String email,
            @NotBlank @Size(min = 8) String password,
            @NotNull Role role,
            @Pattern(regexp = "^(0x[0-9a-fA-F]{40})?$", message = "must be a valid Ethereum address") String walletAddress
    ) {}

    public record UserResponse(
            Long id,
            String fullName,
            String email,
            Role role,
            String walletAddress,
            boolean enabled,
            Instant createdAt
    ) {}
}
