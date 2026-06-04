package com.uhr.payroll.dto;
import java.util.UUID;
public record FnFResponse(UUID employeeId, Double pendingSalary, Double leaveEncashment, Double gratuity, Double bonus, Double deductions, Double netPayable, String message) {}
