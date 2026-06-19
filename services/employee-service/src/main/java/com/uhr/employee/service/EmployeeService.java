package com.uhr.employee.service;
import com.uhr.employee.entity.Employee;
import com.uhr.employee.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EmployeeService {
  private final EmployeeRepository repo;
  private final FieldMaskingService fieldMaskingService;
  private final AtomicLong counter = new AtomicLong(1000);

  public List<Employee> findAll() {
    return repo.findAll().stream().map(fieldMaskingService::maskForCurrentUser).collect(Collectors.toList());
  }
  public Employee findById(UUID id) {
    return fieldMaskingService.maskForCurrentUser(repo.findById(id).orElseThrow());
  }
  @Transactional
  public Employee create(Employee e) {
    if (e.getEmployeeId() == null) e.setEmployeeId(generateEmployeeId());
    if (repo.existsByEmployeeId(e.getEmployeeId())) throw new RuntimeException("Employee ID already exists");
    if (repo.existsByEmail(e.getEmail())) throw new RuntimeException("Email already exists");
    return repo.save(e);
  }
  @Transactional
  public Employee update(UUID id, Employee e) {
    Employee existing = findById(id);
    existing.setFirstName(e.getFirstName());
    existing.setLastName(e.getLastName());
    existing.setPhone(e.getPhone());
    existing.setDepartmentId(e.getDepartmentId());
    existing.setPositionId(e.getPositionId());
    existing.setReportingManagerId(e.getReportingManagerId());
    existing.setEmploymentType(e.getEmploymentType());
    existing.setWorkMode(e.getWorkMode());
    return repo.save(existing);
  }
  @Transactional
  public void delete(UUID id) { repo.deleteById(id); }
  public long countActive() { return repo.countActiveEmployees(); }
  private String generateEmployeeId() { return "EMP-" + counter.incrementAndGet(); }
}
