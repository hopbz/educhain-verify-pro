package com.educhain.verify.dto;

import com.educhain.verify.domain.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;

public class AuthDtos {
    public record LoginRequest(@Email @NotBlank String email, @NotBlank String password) {}
    public record LoginResponse(String token, Long userId, String fullName, String email, Role role, String walletAddress) {}
    public record RegisterRequest(
            @NotBlank @Size(max = 120) String fullName,
            @Email @NotBlank @Size(max = 160) String email,
            @NotBlank @Size(min = 8, max = 100) String password,
            @Pattern(regexp = "^(0x[0-9a-fA-F]{40})?$", message = "must be a valid Ethereum address") String walletAddress
    ) {}
    public record SetupStatus(boolean initialized) {}
    public record InitializeRequest(
            @NotBlank String fullName,
            @Email @NotBlank String email,
            @NotBlank @Size(min = 8, max = 100) String password,
            @Pattern(regexp = "^(0x[0-9a-fA-F]{40})?$", message = "must be a valid Ethereum address") String walletAddress
    ) {}
}
