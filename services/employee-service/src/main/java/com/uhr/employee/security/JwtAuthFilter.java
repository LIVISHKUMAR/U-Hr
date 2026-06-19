package com.uhr.employee.security;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Resolves Spring Security authorities from the JWT issued by
 * auth-service. Supports the RBAC v2 multi-role/permission shape
 * ({@code roles} + {@code perms} claims) and falls back to the legacy
 * {@code role} claim so existing tokens keep working.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (StringUtils.hasText(header) && header.startsWith("Bearer ")) {
            String token = header.substring(7);
            try {
                Claims claims = jwtService.parse(token);
                String type = claims.get("type", String.class);
                if (!"access".equals(type)) {
                    chain.doFilter(request, response);
                    return;
                }
                String userId = claims.getSubject();
                Collection<SimpleGrantedAuthority> auth = buildAuthorities(claims);
                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(UUID.fromString(userId), null, auth);
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authToken);
            } catch (Exception ex) {
                log.debug("JWT validation failed: {}", ex.getMessage());
                SecurityContextHolder.clearContext();
            }
        }
        chain.doFilter(request, response);
    }

    @SuppressWarnings("unchecked")
    static Collection<SimpleGrantedAuthority> buildAuthorities(Claims claims) {
        Set<SimpleGrantedAuthority> result = new LinkedHashSet<>();
        String legacyRole = claims.get("role", String.class);
        if (legacyRole != null && !legacyRole.isBlank()) {
            result.add(new SimpleGrantedAuthority("ROLE_" + legacyRole));
        }
        Object rolesClaim = claims.get("roles");
        if (rolesClaim instanceof List<?> list) {
            for (Object r : list) {
                if (r != null) result.add(new SimpleGrantedAuthority("ROLE_" + r));
            }
        }
        Object permsClaim = claims.get("perms");
        if (permsClaim instanceof List<?> plist) {
            for (Object p : plist) {
                if (p != null) result.add(new SimpleGrantedAuthority("PERM_" + p));
            }
        }
        return new ArrayList<>(result);
    }
}
