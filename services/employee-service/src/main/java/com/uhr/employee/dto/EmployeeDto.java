package com.uhr.employee.dto;
import lombok.Data;
import java.time.LocalDate;
import java.util.UUID;
@Data
public class EmployeeDto {
  private UUID id;
  private String employeeId;
  private String firstName;
  private String lastName;
  private String email;
  private String phone;
  private String departmentName;
  private String designation;
  private LocalDate dateOfJoining;
  private String employmentType;
  private String employmentStatus;
  private String workMode;
  private String reportingManager;
  private String avatar;
}
