package com.uhr.onboarding.controller;

import com.uhr.onboarding.entity.DocumentVerification;
import com.uhr.onboarding.entity.OnboardingRecord;
import com.uhr.onboarding.entity.OnboardingTask;
import com.uhr.onboarding.service.OnboardingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/onboarding")
@RequiredArgsConstructor
public class OnboardingController {

    private final OnboardingService service;

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<List<OnboardingRecord>> getRecords(@RequestParam UUID companyId) {
        return ResponseEntity.ok(service.getRecords(companyId));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<OnboardingRecord> getRecord(@PathVariable UUID id) {
        return ResponseEntity.ok(service.getRecord(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<OnboardingRecord> createRecord(@RequestBody OnboardingRecord record) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createRecord(record));
    }

    @PutMapping("/{id}/stage")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<OnboardingRecord> updateStage(@PathVariable UUID id, @RequestParam String stage) {
        return ResponseEntity.ok(service.updateStage(id, stage));
    }

    @PutMapping("/{id}/complete")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<OnboardingRecord> completeOnboarding(@PathVariable UUID id) {
        return ResponseEntity.ok(service.completeOnboarding(id));
    }

    @GetMapping("/{recordId}/tasks")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE','DEPARTMENT_HEAD')")
    public ResponseEntity<List<OnboardingTask>> getTasks(@PathVariable UUID recordId) {
        return ResponseEntity.ok(service.getTasks(recordId));
    }

    @PostMapping("/{recordId}/tasks")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<OnboardingTask> createTask(@PathVariable UUID recordId, @RequestBody OnboardingTask task) {
        task.setOnboardingRecordId(recordId);
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createTask(task));
    }

    @PutMapping("/tasks/{taskId}/complete")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','DEPARTMENT_HEAD')")
    public ResponseEntity<OnboardingTask> completeTask(@PathVariable UUID taskId) {
        return ResponseEntity.ok(service.completeTask(taskId));
    }

    @GetMapping("/{recordId}/documents")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<List<DocumentVerification>> getDocuments(@PathVariable UUID recordId) {
        return ResponseEntity.ok(service.getDocuments(recordId));
    }

    @PostMapping("/{recordId}/documents")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<DocumentVerification> uploadDocument(@PathVariable UUID recordId, @RequestBody DocumentVerification doc) {
        doc.setOnboardingRecordId(recordId);
        return ResponseEntity.status(HttpStatus.CREATED).body(service.uploadDocument(doc));
    }

    @PutMapping("/documents/{docId}/verify")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<DocumentVerification> verifyDocument(
            @PathVariable UUID docId,
            @RequestParam String verifiedBy,
            @RequestParam String status,
            @RequestParam(required = false) String remarks) {
        return ResponseEntity.ok(service.verifyDocument(docId, verifiedBy, status, remarks));
    }
}
