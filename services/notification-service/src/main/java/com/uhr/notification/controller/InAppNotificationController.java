package com.uhr.notification.controller;

import com.uhr.notification.dto.InAppNotificationRequest;
import com.uhr.notification.entity.InAppNotification;
import com.uhr.notification.service.InAppNotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/notifications/in-app")
@RequiredArgsConstructor
public class InAppNotificationController {

    private final InAppNotificationService service;

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<InAppNotification> create(@RequestBody InAppNotificationRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(req));
    }

    @GetMapping("/recipient/{userId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<InAppNotification>> list(@PathVariable UUID userId) {
        return ResponseEntity.ok(service.listForUser(userId));
    }

    @GetMapping("/recipient/{userId}/unread")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<InAppNotification>> unread(@PathVariable UUID userId) {
        return ResponseEntity.ok(service.listUnread(userId));
    }

    @GetMapping("/recipient/{userId}/unread-count")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Map<String, Long>> unreadCount(@PathVariable UUID userId) {
        return ResponseEntity.ok(Map.of("count", service.unreadCount(userId)));
    }

    @PutMapping("/{id}/read")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<InAppNotification> markRead(@PathVariable UUID id) {
        return ResponseEntity.ok(service.markRead(id));
    }

    @PutMapping("/recipient/{userId}/read-all")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Map<String, Integer>> markAllRead(@PathVariable UUID userId) {
        int count = service.markAllRead(userId);
        return ResponseEntity.ok(Map.of("updated", count));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
