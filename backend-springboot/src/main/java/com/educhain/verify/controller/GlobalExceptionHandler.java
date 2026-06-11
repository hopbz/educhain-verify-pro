package com.educhain.verify.controller;

import com.educhain.verify.exception.BlockchainBusinessException;
import com.educhain.verify.exception.BlockchainUnavailableException;
import com.educhain.verify.exception.RateLimitExceededException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.Map;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<?> validation(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().stream().findFirst()
                .map(err -> err.getField() + ": " + err.getDefaultMessage()).orElse("Validation error");
        return error(HttpStatus.BAD_REQUEST, message);
    }

    @ExceptionHandler({IllegalArgumentException.class, BlockchainBusinessException.class})
    ResponseEntity<?> badRequest(Exception e) {
        return error(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler(BadCredentialsException.class)
    ResponseEntity<?> unauthorized(BadCredentialsException e) {
        return error(HttpStatus.UNAUTHORIZED, "Email hoặc mật khẩu không đúng.");
    }

    @ExceptionHandler(AccessDeniedException.class)
    ResponseEntity<?> forbidden(AccessDeniedException e) {
        return error(HttpStatus.FORBIDDEN, "Bạn không có quyền thực hiện thao tác này.");
    }

    @ExceptionHandler(BlockchainUnavailableException.class)
    ResponseEntity<?> blockchainUnavailable(BlockchainUnavailableException e) {
        log.error("Blockchain integration unavailable", e);
        return error(HttpStatus.SERVICE_UNAVAILABLE, "Blockchain tạm thời không khả dụng. Vui lòng thử lại sau.");
    }

    @ExceptionHandler(RateLimitExceededException.class)
    ResponseEntity<?> rateLimited(RateLimitExceededException e) {
        return error(HttpStatus.TOO_MANY_REQUESTS, e.getMessage());
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<?> general(Exception e) {
        log.error("Unhandled server exception", e);
        return error(HttpStatus.INTERNAL_SERVER_ERROR, "Hệ thống đang gặp lỗi, vui lòng thử lại sau.");
    }

    private ResponseEntity<?> error(HttpStatus status, String message) {
        String safeMessage = message == null || message.isBlank() ? "Unexpected server error" : message;
        return ResponseEntity.status(status).body(Map.of("timestamp", Instant.now().toString(), "status", status.value(), "message", safeMessage));
    }
}
