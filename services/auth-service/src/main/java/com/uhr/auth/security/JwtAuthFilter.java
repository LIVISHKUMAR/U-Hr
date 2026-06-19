package com.uhr.auth.security;

import com.uhr.auth.repository.RevokedTokenRepository;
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
 * Validates the incoming JWT and translates its claims into Spring Security
 * {@link org.springframework.security.core.GrantedAuthority} instances.
 *
 * Authority schema (backward compatible):
 * <ul>
 *   <li>{@code ROLE_<X>}  – one per role in {@code roles} claim and one for the legacy {@code role} claim.</li>
 *   <li>{@code PERM_<x.y>} – one per permission in {@code perms} claim (e.g. {@code PERM_employee.read}).</li>
 * </ul>
 *
 * This means existing {@code @PreAuthorize("hasRole('SUPER_ADMIN')")}
 * checks keep working while new code can use
 * {@code @PreAuthorize("hasAuthority('PERM_employee.read')")}.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final RevokedTokenRepository revokedTokenRepository;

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
                String jti = claims.getId();
                if (jti != null && revokedTokenRepository.existsByJti(jti)) {
                    chain.doFilter(request, response);
                    return;
                }
                String userId = claims.getSubject();
                Collection<SimpleGrantedAuthority> authorities = buildAuthorities(claims);
                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(UUID.fromString(userId), null, authorities);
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
