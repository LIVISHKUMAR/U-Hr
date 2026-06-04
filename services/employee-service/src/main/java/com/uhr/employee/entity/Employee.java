package com.uhr.employee.entity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;
@Data
@NoArgsConstructor
@Entity
@Table(name = "employees")
public class Employee {
  @Id @GeneratedValue(strategy = GenerationType.UUID) private UUID id;
  @Column(unique=true,nullable=false) private String employeeId;
  @Column(nullable=false) private String firstName;
  @Column private String middleName;
  @Column(nullable=false) private String lastName;
  @Column(unique=true,nullable=false) private String email;
  @Column private String personalEmail;
  @Column private String phone;
  @Column private String mobile;
  private LocalDate dateOfBirth;
  private String gender;
  private String bloodGroup;
  private String maritalStatus;
  private String nationality;
  private String photographUrl;
  private UUID positionId;
  private UUID departmentId;
  private UUID reportingManagerId;
  private String employmentType;
  private String employmentStatus;
  private LocalDate dateOfJoining;
  private LocalDate confirmationDate;
  private LocalDate probationEndDate;
  private UUID locationId;
  private String workMode;
  private Boolean isActive=true;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;
  @PrePersist protected void onCreate() { createdAt=updatedAt=LocalDateTime.now(); }
  @PreUpdate protected void onUpdate() { updatedAt=LocalDateTime.now(); }
}
