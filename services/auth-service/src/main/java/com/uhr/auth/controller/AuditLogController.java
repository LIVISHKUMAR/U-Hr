package com.uhr.auth.controller;

import com.uhr.auth.audit.AuditLog;
import com.uhr.auth.audit.AuditLogDto;
import com.uhr.auth.audit.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Read-only audit log browser. Restricted to users with
 * {@code PERM_audit.read}.
 */
@RestController
@RequestMapping("/api/v1/audit-logs")
@RequiredArgsConstructor
public class AuditLogController {

    private final AuditLogRepository repository;

    @GetMapping
    @PreAuthorize("hasAuthority('PERM_audit.read')")
    public Page<AuditLogDto> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size,
            @RequestParam(required = false) String actorUsername,
            @RequestParam(required = false) String module,
            @RequestParam(required = false) String action,
            @RequestParam(required = false) String outcome,
            @RequestParam(required = false) String entityType,
            @RequestParam(required = false) UUID entityId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant since,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant until
    ) {
        Pageable pageable = PageRequest.of(page, Math.min(size, 200), Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<AuditLog> rows = repository.search(actorUsername, module, action, outcome,
                entityType, entityId, since, until, pageable);
        return rows.map(AuditLogDto::from);
    }

    @GetMapping("/recent")
    @PreAuthorize("hasAuthority('PERM_audit.read')")
    public List<AuditLogDto> recent(@RequestParam String actorUsername) {
        return repository.findTop100ByActorUsernameOrderByCreatedAtDesc(actorUsername)
                .stream().map(AuditLogDto::from).toList();
    }
}
