package com.uhr.auth.security;

import com.uhr.auth.config.JwtProperties;
import com.uhr.auth.entity.User;
import com.uhr.auth.rbac.dto.UserRbacContext;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class JwtService {

    private final JwtProperties props;
    private final SecretKey key;

    public JwtService(JwtProperties props) {
        this.props = props;
        byte[] keyBytes = props.getSecret().getBytes(StandardCharsets.UTF_8);
        if (keyBytes.length < 32) {
            byte[] padded = new byte[32];
            System.arraycopy(keyBytes, 0, padded, 0, keyBytes.length);
            keyBytes = padded;
        }
        this.key = Keys.hmacShaKeyFor(keyBytes);
    }

    /** Legacy single-role token. Kept for backward compatibility. */
    public String generateAccessToken(User user) {
        return generateAccessToken(user, null);
    }

    /**
     * RBAC-v2 aware token. When {@code ctx} is non-null and contains roles
     * / permissions they are added as {@code roles} and {@code perms}
     * claims so downstream services can grant authorities without an
     * extra DB round-trip. The legacy {@code role} claim is always
     * populated to preserve backward compatibility.
     */
    public String generateAccessToken(User user, UserRbacContext ctx) {
        Instant now = Instant.now();
        Instant expiry = now.plusMillis(props.getAccessTokenExpirationMs());
        Map<String, Object> claims = new HashMap<>();
        claims.put("username", user.getUsername());
        claims.put("role", user.getRole());
        claims.put("companyId", user.getCompanyId() != null ? user.getCompanyId().toString() : null);
        claims.put("fullName", user.getFullName());
        claims.put("type", "access");
        if (ctx != null) {
            List<String> roles = ctx.roles();
            List<String> perms = ctx.permissions();
            if (roles != null && !roles.isEmpty()) claims.put("roles", roles);
            if (perms != null && !perms.isEmpty()) claims.put("perms", perms);
        }
        return Jwts.builder()
                .subject(user.getId().toString())
                .claims(claims)
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiry))
                .id(UUID.randomUUID().toString())
                .signWith(key)
                .compact();
    }

    public String generateRefreshToken(User user) {
        Instant now = Instant.now();
        Instant expiry = now.plusMillis(props.getRefreshTokenExpirationMs());
        return Jwts.builder()
                .subject(user.getId().toString())
                .claim("type", "refresh")
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiry))
                .id(UUID.randomUUID().toString())
                .signWith(key)
                .compact();
    }

    public Claims parse(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /** Legacy response shape (single role). */
    public Map<String, Object> buildTokenResponse(User user, String accessToken, String refreshToken) {
        return buildTokenResponse(user, accessToken, refreshToken, null);
    }

    /**
     * Token response including the RBAC v2 context when available. The
     * legacy {@code user.role} field is always present so existing UIs
     * keep working.
     */
    public Map<String, Object> buildTokenResponse(User user, String accessToken, String refreshToken,
                                                  UserRbacContext ctx) {
        Map<String, Object> userPayload = new HashMap<>();
        userPayload.put("id", user.getId().toString());
        userPayload.put("username", user.getUsername());
        userPayload.put("email", user.getEmail() != null ? user.getEmail() : "");
        userPayload.put("fullName", user.getFullName() != null ? user.getFullName() : "");
        userPayload.put("role", user.getRole());
        userPayload.put("companyId", user.getCompanyId() != null ? user.getCompanyId().toString() : "");
        if (ctx != null) {
            userPayload.put("roles", ctx.roles() != null ? ctx.roles() : List.of());
            userPayload.put("permissions", ctx.permissions() != null ? ctx.permissions() : List.of());
        } else {
            userPayload.put("roles", user.getRole() != null ? List.of(user.getRole()) : List.of());
            userPayload.put("permissions", List.of());
        }
        Map<String, Object> response = new HashMap<>();
        response.put("accessToken", accessToken);
        response.put("refreshToken", refreshToken);
        response.put("tokenType", "Bearer");
        response.put("expiresInMs", props.getAccessTokenExpirationMs());
        response.put("user", userPayload);
        return response;
    }
}
