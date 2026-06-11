package com.educhain.verify.service;

import com.educhain.verify.domain.Role;
import com.educhain.verify.dto.AuthDtos.InitializeRequest;
import com.educhain.verify.dto.AuthDtos.LoginResponse;
import com.educhain.verify.dto.AuthDtos.SetupStatus;
import com.educhain.verify.entity.UserAccount;
import com.educhain.verify.repository.UserAccountRepository;
import com.educhain.verify.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SetupService {
    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public SetupStatus status() {
        return new SetupStatus(userAccountRepository.count() > 0);
    }

    @Transactional
    public synchronized LoginResponse initialize(InitializeRequest request) {
        if (userAccountRepository.count() > 0) {
            throw new IllegalStateException("Hệ thống đã được khởi tạo.");
        }
        UserAccount admin = userAccountRepository.save(UserAccount.builder()
                .fullName(request.fullName().trim())
                .email(request.email().trim().toLowerCase())
                .passwordHash(passwordEncoder.encode(request.password()))
                .role(Role.ADMIN)
                .walletAddress(blankToNull(request.walletAddress()))
                .enabled(true)
                .build());
        return new LoginResponse(jwtService.generateToken(admin), admin.getId(), admin.getFullName(),
                admin.getEmail(), admin.getRole(), admin.getWalletAddress());
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
