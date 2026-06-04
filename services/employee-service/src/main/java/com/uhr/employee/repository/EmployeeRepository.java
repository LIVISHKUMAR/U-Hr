package com.uhr.employee.repository;
import com.uhr.employee.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
@Repository
public interface EmployeeRepository extends JpaRepository<Employee,UUID>{
  Optional<Employee> findByEmail(String email);
  Optional<Employee> findByEmployeeId(String employeeId);
  boolean existsByEmployeeId(String employeeId);
  boolean existsByEmail(String email);
  List<Employee> findByDepartmentId(UUID departmentId);
  List<Employee> findByEmploymentStatus(String status);
  @Query("SELECT COUNT(e) FROM Employee e WHERE e.isActive = true")
  long countActiveEmployees();
}
