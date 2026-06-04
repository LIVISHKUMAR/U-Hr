package com.uhr.auth.helper;

import com.uhr.auth.entity.User;
import com.uhr.auth.exception.UnauthorizedException;
import com.uhr.auth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class AuthHelper {

    private final UserRepository userRepository;

    public User currentUser() {
        Object principal = SecurityContextHolder.getContext().getAuthentication() != null
                ? SecurityContextHolder.getContext().getAuthentication().getPrincipal()
                : null;
        if (!(principal instanceof UUID userId)) {
            throw new UnauthorizedException("Not authenticated");
        }
        return userRepository.findById(userId)
                .orElseThrow(() -> new UnauthorizedException("User not found"));
    }

    public UUID currentUserId() {
        return currentUser().getId();
    }
}
