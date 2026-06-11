package com.educhain.verify.service;

import com.educhain.verify.dto.AuthDtos.LoginRequest;
import com.educhain.verify.dto.AuthDtos.LoginResponse;
import com.educhain.verify.dto.AuthDtos.RegisterRequest;
import com.educhain.verify.domain.Role;
import com.educhain.verify.entity.UserAccount;
import com.educhain.verify.repository.UserAccountRepository;
import com.educhain.verify.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserAccountRepository userAccountRepository;
    private final LoginRateLimiter loginRateLimiter;
    private final PasswordEncoder passwordEncoder;

    public LoginResponse login(LoginRequest request, String clientIp) {
        loginRateLimiter.check(clientIp, request.email());
        try {
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.email(), request.password()));
            UserAccount user = userAccountRepository.findByEmail(request.email()).orElseThrow();
            loginRateLimiter.clear(clientIp, request.email());
            return new LoginResponse(jwtService.generateToken(user), user.getId(), user.getFullName(), user.getEmail(), user.getRole(), user.getWalletAddress());
        } catch (BadCredentialsException exception) {
            loginRateLimiter.recordFailure(clientIp, request.email());
            throw exception;
        }
    }

    @Transactional
    public LoginResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (userAccountRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email đã được sử dụng.");
        }
        UserAccount user = userAccountRepository.save(UserAccount.builder()
                .fullName(request.fullName().trim())
                .email(email)
                .passwordHash(passwordEncoder.encode(request.password()))
                .role(Role.STUDENT)
                .walletAddress(blankToNull(request.walletAddress()))
                .enabled(true)
                .build());
        return new LoginResponse(jwtService.generateToken(user), user.getId(), user.getFullName(),
                user.getEmail(), user.getRole(), user.getWalletAddress());
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
