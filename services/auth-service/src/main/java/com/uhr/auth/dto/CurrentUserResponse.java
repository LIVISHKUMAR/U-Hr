package com.uhr.auth.dto;

import com.uhr.auth.entity.User;

import java.util.UUID;

public record CurrentUserResponse(
        UUID id,
        String username,
        String email,
        String fullName,
        String role,
        UUID companyId,
        boolean isActive
) {
    public static CurrentUserResponse from(User u) {
        return new CurrentUserResponse(
                u.getId(),
                u.getUsername(),
                u.getEmail(),
                u.getFullName(),
                u.getRole(),
                u.getCompanyId(),
                Boolean.TRUE.equals(u.getIsActive())
        );
    }
}
