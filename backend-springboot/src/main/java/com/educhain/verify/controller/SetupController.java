package com.educhain.verify.controller;

import com.educhain.verify.dto.AuthDtos.InitializeRequest;
import com.educhain.verify.dto.AuthDtos.LoginResponse;
import com.educhain.verify.dto.AuthDtos.SetupStatus;
import com.educhain.verify.service.SetupService;
import com.educhain.verify.service.SetupRateLimiter;
import com.educhain.verify.config.AppProperties;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/setup")
@RequiredArgsConstructor
public class SetupController {
    private final SetupService setupService;
    private final SetupRateLimiter setupRateLimiter;
    private final AppProperties appProperties;

    @GetMapping("/status")
    public SetupStatus status() {
        return setupService.status();
    }

    @PostMapping("/initialize")
    public LoginResponse initialize(
            @Valid @RequestBody InitializeRequest request,
            @RequestHeader(value = "X-Setup-Token", required = false) String setupToken,
            HttpServletRequest httpRequest
    ) {
        String clientIp = httpRequest.getRemoteAddr();
        setupRateLimiter.check(clientIp);
        String expectedToken = appProperties.getSetupToken();
        if (expectedToken != null && !expectedToken.isBlank() && !expectedToken.equals(setupToken)) {
            throw new IllegalArgumentException("Setup token không hợp lệ.");
        }
        LoginResponse response = setupService.initialize(request);
        setupRateLimiter.clear(clientIp);
        return response;
    }
}
