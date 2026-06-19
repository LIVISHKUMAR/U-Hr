package com.uhr.attendance.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record RegularizationRequest(
        @NotNull UUID employeeId,
        @NotNull LocalDate attendanceDate,
        LocalDateTime requestedCheckIn,
        LocalDateTime requestedCheckOut,
        @NotNull String reason
) {}
