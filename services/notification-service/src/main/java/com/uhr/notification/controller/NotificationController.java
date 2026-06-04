package com.uhr.notification.controller;

import com.uhr.notification.dto.SendNotificationRequest;
import com.uhr.notification.entity.Notification;
import com.uhr.notification.entity.NotificationTemplate;
import com.uhr.notification.repository.NotificationRepository;
import com.uhr.notification.repository.NotificationTemplateRepository;
import com.uhr.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService service;
    private final NotificationRepository notificationRepo;
    private final NotificationTemplateRepository templateRepo;

    @PostMapping("/send")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE','PAYROLL_MANAGER')")
    public ResponseEntity<Notification> send(@RequestBody SendNotificationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.send(request));
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Notification> getById(@PathVariable UUID id) {
        return notificationRepo.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/recipient/{recipientId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<Notification>> getByRecipient(@PathVariable String recipientId) {
        return ResponseEntity.ok(notificationRepo.findByRecipientId(recipientId));
    }

    @GetMapping("/templates")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<NotificationTemplate>> getAllTemplates() {
        return ResponseEntity.ok(templateRepo.findAll());
    }

    @PostMapping("/templates")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<NotificationTemplate> createTemplate(@RequestBody NotificationTemplate template) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createTemplate(template));
    }

    @PostMapping("/templates/seed")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN')")
    public ResponseEntity<Map<String, String>> seedDefaults() {
        service.seedDefaultTemplates();
        return ResponseEntity.ok(Map.of("message", "Default templates seeded"));
    }
}
