package com.uhr.approval.controller;

import com.uhr.approval.entity.ApprovalDelegation;
import com.uhr.approval.service.ApprovalService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/approvals/delegations")
@RequiredArgsConstructor
public class DelegationController {

    private final ApprovalService service;

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApprovalDelegation> create(@RequestBody ApprovalDelegation delegation) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createDelegation(delegation));
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<ApprovalDelegation>> list() {
        return ResponseEntity.ok(service.listAllDelegations());
    }

    @GetMapping("/mine")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<ApprovalDelegation>> mine(@RequestParam UUID delegatorId) {
        return ResponseEntity.ok(service.listDelegationsForUser(delegatorId));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> revoke(@PathVariable UUID id) {
        service.revokeDelegation(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/revoke")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApprovalDelegation> revokeSoft(@PathVariable UUID id) {
        return ResponseEntity.ok(service.softRevokeDelegation(id));
    }
}
