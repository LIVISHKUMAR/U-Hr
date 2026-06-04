package com.uhr.auth.controller;

import com.uhr.auth.dto.ChangePasswordRequest;
import com.uhr.auth.dto.CurrentUserResponse;
import com.uhr.auth.dto.LoginRequest;
import com.uhr.auth.dto.MessageResponse;
import com.uhr.auth.dto.RefreshRequest;
import com.uhr.auth.entity.RevokedToken;
import com.uhr.auth.entity.User;
import com.uhr.auth.exception.UnauthorizedException;
import com.uhr.auth.helper.AuthHelper;
import com.uhr.auth.repository.RevokedTokenRepository;
import com.uhr.auth.security.JwtService;
import com.uhr.auth.service.AuthService;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final JwtService jwtService;
    private final AuthHelper authHelper;
    private final PasswordEncoder passwordEncoder;
    private final RevokedTokenRepository revokedTokenRepository;

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request.username(), request.password()));
    }

    @PostMapping("/refresh")
    public ResponseEntity<Map<String, Object>> refresh(@Valid @RequestBody RefreshRequest request) {
        return ResponseEntity.ok(authService.refresh(request.refreshToken()));
    }

    @GetMapping("/me")
    public ResponseEntity<CurrentUserResponse> me() {
        User user = authHelper.currentUser();
        return ResponseEntity.ok(CurrentUserResponse.from(user));
    }

    @PostMapping("/change-password")
    @Transactional
    public ResponseEntity<MessageResponse> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        User user = authHelper.currentUser();
        if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw new UnauthorizedException("Current password is incorrect");
        }
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        authService.save(user);
        return ResponseEntity.ok(new MessageResponse("Password changed successfully"));
    }

    @PostMapping("/logout")
    @Transactional
    public ResponseEntity<MessageResponse> logout(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);
            try {
                Claims claims = jwtService.parse(token);
                String jti = claims.getId();
                Instant exp = claims.getExpiration().toInstant();
                if (jti != null && !revokedTokenRepository.existsByJti(jti)) {
                    String sub = claims.getSubject();
                    UUID userId = sub != null ? UUID.fromString(sub) : null;
                    RevokedToken revoked = RevokedToken.builder()
                            .jti(jti)
                            .userId(userId)
                            .revokedAt(Instant.now())
                            .expiresAt(exp)
                            .build();
                    revokedTokenRepository.save(revoked);
                }
            } catch (Exception ignored) {
                // Token was already invalid; nothing to revoke
            }
        }
        return ResponseEntity.ok(new MessageResponse("Logged out"));
    }
}
