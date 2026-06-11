package com.educhain.verify;

import com.educhain.verify.domain.Role;
import com.educhain.verify.dto.AuthDtos.LoginRequest;
import com.educhain.verify.dto.AuthDtos.RegisterRequest;
import com.educhain.verify.entity.UserAccount;
import com.educhain.verify.repository.UserAccountRepository;
import com.educhain.verify.security.JwtService;
import com.educhain.verify.service.AuthService;
import com.educhain.verify.service.LoginRateLimiter;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AuthServiceTest {
    @Test
    void validLoginReturnsJwt() {
        AuthenticationManager authenticationManager = mock(AuthenticationManager.class);
        JwtService jwtService = mock(JwtService.class);
        UserAccountRepository users = mock(UserAccountRepository.class);
        LoginRateLimiter limiter = mock(LoginRateLimiter.class);
        UserAccount user = UserAccount.builder().id(1L).fullName("Issuer").email("issuer@example.org")
                .role(Role.ISSUER).enabled(true).build();
        when(users.findByEmail("issuer@example.org")).thenReturn(Optional.of(user));
        when(jwtService.generateToken(user)).thenReturn("signed-jwt");

        var response = new AuthService(authenticationManager, jwtService, users, limiter, mock(PasswordEncoder.class))
                .login(new LoginRequest("issuer@example.org", "password"), "127.0.0.1");

        assertThat(response.token()).isEqualTo("signed-jwt");
        verify(limiter).clear("127.0.0.1", "issuer@example.org");
    }

    @Test
    void invalidLoginRecordsFailureAndReturnsUnauthorizedError() {
        AuthenticationManager authenticationManager = mock(AuthenticationManager.class);
        LoginRateLimiter limiter = mock(LoginRateLimiter.class);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("bad credentials"));
        AuthService service = new AuthService(authenticationManager, mock(JwtService.class),
                mock(UserAccountRepository.class), limiter, mock(PasswordEncoder.class));

        assertThatThrownBy(() -> service.login(
                new LoginRequest("issuer@example.org", "wrong"), "127.0.0.1"
        )).isInstanceOf(BadCredentialsException.class);
        verify(limiter).recordFailure("127.0.0.1", "issuer@example.org");
    }

    @Test
    void registrationCreatesStudentAccountAndReturnsJwt() {
        UserAccountRepository users = mock(UserAccountRepository.class);
        JwtService jwtService = mock(JwtService.class);
        PasswordEncoder encoder = mock(PasswordEncoder.class);
        when(encoder.encode("password123")).thenReturn("encoded");
        when(users.save(any(UserAccount.class))).thenAnswer(invocation -> {
            UserAccount user = invocation.getArgument(0);
            user.setId(10L);
            return user;
        });
        when(jwtService.generateToken(any(UserAccount.class))).thenReturn("registered-jwt");
        AuthService service = new AuthService(mock(AuthenticationManager.class), jwtService, users,
                mock(LoginRateLimiter.class), encoder);

        var response = service.register(new RegisterRequest(
                "Nguyen Van A", "Student@Example.org", "password123", ""
        ));

        assertThat(response.token()).isEqualTo("registered-jwt");
        assertThat(response.role()).isEqualTo(Role.STUDENT);
        assertThat(response.email()).isEqualTo("student@example.org");
        verify(users).save(argThat(user -> user.getRole() == Role.STUDENT));
    }

    @Test
    void registrationRejectsDuplicateEmail() {
        UserAccountRepository users = mock(UserAccountRepository.class);
        when(users.existsByEmail("student@example.org")).thenReturn(true);
        AuthService service = new AuthService(mock(AuthenticationManager.class), mock(JwtService.class), users,
                mock(LoginRateLimiter.class), mock(PasswordEncoder.class));

        assertThatThrownBy(() -> service.register(new RegisterRequest(
                "Nguyen Van A", "student@example.org", "password123", ""
        ))).isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("đã được sử dụng");
    }
}
