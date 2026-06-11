package com.educhain.verify.controller;

import com.educhain.verify.dto.UserDtos.CreateUserRequest;
import com.educhain.verify.dto.UserDtos.UserResponse;
import com.educhain.verify.service.UserAccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class UserAccountController {
    private final UserAccountService userAccountService;

    @GetMapping
    public List<UserResponse> list() {
        return userAccountService.list();
    }

    @PostMapping
    public UserResponse create(@Valid @RequestBody CreateUserRequest request) {
        return userAccountService.create(request);
    }
}
