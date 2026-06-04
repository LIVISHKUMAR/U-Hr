package com.uhr.auth.config;

import com.uhr.auth.entity.User;
import com.uhr.auth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${uhr.security.bootstrap-admin-username:admin@uhr}")
    private String adminUsername;

    @Value("${uhr.security.bootstrap-admin-password:admin123}")
    private String adminPassword;

    @Value("${uhr.security.bootstrap-admin-email:admin@uhr.com}")
    private String adminEmail;

    @Value("${uhr.security.bootstrap-admin-fullname:HR Admin}")
    private String adminFullName;

    @Override
    public void run(String... args) {
        seedAdminUser();
    }

    private void seedAdminUser() {
        if (userRepository.existsByUsername(adminUsername)) {
            log.info("Bootstrap admin user [{}] already exists. Skipping seed.", adminUsername);
            return;
        }
        String hash = passwordEncoder.encode(adminPassword);
        User admin = User.builder()
                .id(UUID.randomUUID())
                .username(adminUsername)
                .email(adminEmail)
                .passwordHash(hash)
                .fullName(adminFullName)
                .role("SUPER_ADMIN")
                .isActive(true)
                .isLocked(false)
                .failedLoginAttempts(0)
                .build();
        userRepository.save(admin);
        log.info("Seeded default admin user: {} (password: {})", adminUsername, adminPassword);
    }
}
