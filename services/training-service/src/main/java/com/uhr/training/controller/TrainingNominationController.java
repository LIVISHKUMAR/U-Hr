package com.uhr.training.controller;

import com.uhr.training.entity.TrainingNomination;
import com.uhr.training.service.TrainingNominationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/training/nominations")
@RequiredArgsConstructor
public class TrainingNominationController {

    private final TrainingNominationService service;

    @GetMapping
    public ResponseEntity<List<TrainingNomination>> list(@RequestParam(required = false) UUID employeeId,
                                                          @RequestParam(required = false) UUID programId,
                                                          @RequestParam(required = false) UUID managerId) {
        if (employeeId != null) return ResponseEntity.ok(service.listByEmployee(employeeId));
        if (programId != null) return ResponseEntity.ok(service.listByProgram(programId));
        if (managerId != null) return ResponseEntity.ok(service.listPendingForManager(managerId));
        return ResponseEntity.ok(List.of());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TrainingNomination> get(@PathVariable UUID id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @PostMapping
    public ResponseEntity<TrainingNomination> create(@RequestBody TrainingNomination nomination) {
        return ResponseEntity.ok(service.create(nomination));
    }

    @PostMapping("/{id}/manager-approve")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_ADMIN','HR_MANAGER','MANAGER')")
    public ResponseEntity<TrainingNomination> managerApprove(@PathVariable UUID id,
                                                              @RequestParam UUID managerId,
                                                              @RequestBody(required = false) Map<String, String> body) {
        return ResponseEntity.ok(service.managerApprove(id, managerId, body != null ? body.get("comments") : null));
    }

    @PostMapping("/{id}/lnd-approve")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_ADMIN','HR_MANAGER')")
    public ResponseEntity<TrainingNomination> lndApprove(@PathVariable UUID id,
                                                          @RequestParam UUID lndId,
                                                          @RequestBody(required = false) Map<String, String> body) {
        return ResponseEntity.ok(service.lndApprove(id, lndId, body != null ? body.get("comments") : null));
    }

    @PostMapping("/{id}/enroll")
    public ResponseEntity<TrainingNomination> enroll(@PathVariable UUID id) {
        return ResponseEntity.ok(service.enroll(id));
    }

    @PostMapping("/{id}/complete")
    public ResponseEntity<TrainingNomination> complete(@PathVariable UUID id,
                                                        @RequestBody Map<String, Object> body) {
        java.math.BigDecimal score = body.get("score") != null ? new java.math.BigDecimal(body.get("score").toString()) : null;
        return ResponseEntity.ok(service.complete(id, score, (String) body.get("certificateUrl")));
    }

    @PostMapping("/{id}/reject")
    public ResponseEntity<TrainingNomination> reject(@PathVariable UUID id,
                                                      @RequestBody(required = false) Map<String, String> body) {
        return ResponseEntity.ok(service.reject(id, body != null ? body.get("comments") : null));
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<TrainingNomination> cancel(@PathVariable UUID id) {
        return ResponseEntity.ok(service.cancel(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
