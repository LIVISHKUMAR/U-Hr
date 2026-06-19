package com.uhr.employee.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Read-only view of the current user's authorities. Pure local inspection
 * of the SecurityContext — no DB calls. Use the methods in service code
 * to gate field-level masking, e.g.
 * {@code if (ctx.hasAuthority("PERM_employee.read")) { ... }}.
 */
@Component
public class AuthContext {

    public List<SimpleGrantedAuthority> authorities() {
        Authentication a = SecurityContextHolder.getContext().getAuthentication();
        if (a == null || a.getAuthorities() == null) return List.of();
        return a.getAuthorities().stream()
                .map(g -> (SimpleGrantedAuthority) g)
                .collect(Collectors.toList());
    }

    public Set<String> authorityStrings() {
        return authorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());
    }

    public boolean hasRole(String role) {
        return authorityStrings().contains("ROLE_" + role);
    }

    public boolean hasAuthority(String authority) {
        return authorityStrings().contains(authority);
    }

    public boolean hasAnyRole(Collection<String> roles) {
        for (String r : roles) if (hasRole(r)) return true;
        return false;
    }

    public boolean hasAnyAuthority(Collection<String> authorities) {
        return authorityStrings().stream().anyMatch(authorities::contains);
    }

    public boolean isAuthenticated() {
        Authentication a = SecurityContextHolder.getContext().getAuthentication();
        return a != null && a.isAuthenticated() && a.getPrincipal() != null;
    }
}
