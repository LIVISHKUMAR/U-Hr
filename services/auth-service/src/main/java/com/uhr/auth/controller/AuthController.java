package com.uhr.auth.controller;

import com.uhr.auth.dto.CurrentUserResponse;
import com.uhr.auth.entity.User;
import com.uhr.auth.exception.UnauthorizedException;
import com.uhr.auth.helper.AuthHelper;
import com.uhr.auth.rbac.dto.PasswordResetRequest;
import com.uhr.auth.rbac.dto.PasswordResetConfirm;
import com.uhr.auth.rbac.service.PasswordResetService;
import com.uhr.auth.rbac.service.RbacService;
import com.uhr.auth.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthHelper authHelper;
    private final RbacService rbacService;
    private final PasswordResetService passwordResetService;
    private final AuthService authService;

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody LoginRequest req) {
        return authService.login(req.username(), req.password());
    }

    @PostMapping("/refresh")
    public Map<String, Object> refresh(@RequestBody RefreshRequest req) {
        return authService.refresh(req.refreshToken());
    }

    @GetMapping("/me")
    public CurrentUserResponse me() {
        User u = authHelper.currentUser();
        if (u == null) throw new UnauthorizedException("Not authenticated");
        return CurrentUserResponse.from(u, rbacService.contextFor(u));
    }

    @PostMapping("/password-reset/request")
    public ResponseEntity<Map<String, String>> requestReset(@Valid @RequestBody PasswordResetRequest req) {
        passwordResetService.request(req.email());
        return ResponseEntity.ok(Map.of("status", "ok"));
    }

    @PostMapping("/password-reset/confirm")
    public ResponseEntity<Map<String, String>> confirmReset(@Valid @RequestBody PasswordResetConfirm req) {
        passwordResetService.confirm(req.token(), req.newPassword());
        return ResponseEntity.ok(Map.of("status", "ok"));
    }

    public record LoginRequest(String username, String password) {}
    public record RefreshRequest(String refreshToken) {}
}
