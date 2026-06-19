package com.uhr.employee.controller;
import com.uhr.employee.entity.Employee;
import com.uhr.employee.service.DuplicateDetectionService;
import com.uhr.employee.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/employees")
@RequiredArgsConstructor
public class EmployeeController {
  private final EmployeeService service;
  private final DuplicateDetectionService duplicateService;

  @GetMapping
  @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
  public ResponseEntity<List<Employee>> list() { return ResponseEntity.ok(service.findAll()); }
  @GetMapping("/{id}")
  @PreAuthorize("isAuthenticated()")
  public ResponseEntity<Employee> get(@PathVariable UUID id) { return ResponseEntity.ok(service.findById(id)); }
  @PostMapping
  @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
  public ResponseEntity<Employee> create(@RequestBody Employee e) { return ResponseEntity.status(HttpStatus.CREATED).body(service.create(e)); }
  @PutMapping("/{id}")
  @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
  public ResponseEntity<Employee> update(@PathVariable UUID id, @RequestBody Employee e) { return ResponseEntity.ok(service.update(id, e)); }
  @DeleteMapping("/{id}")
  @PreAuthorize("hasRole('SUPER_ADMIN')")
  public ResponseEntity<Void> delete(@PathVariable UUID id) { service.delete(id); return ResponseEntity.noContent().build(); }

  // -------- Phase 1.3 follow-up: duplicate detection --------
  @GetMapping("/{id}/duplicates")
  @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
  public ResponseEntity<DuplicateDetectionService.DuplicateReport> duplicates(@PathVariable UUID id) {
      return ResponseEntity.ok(duplicateService.detect(id));
  }

  @GetMapping("/duplicates/quick-check")
  @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
  public ResponseEntity<List<DuplicateDetectionService.DuplicateMatch>> quickCheck(
          @RequestParam(required = false) String email,
          @RequestParam(required = false) String mobile,
          @RequestParam(required = false) String govId) {
      return ResponseEntity.ok(duplicateService.quickCheck(email, mobile, govId));
  }
}

