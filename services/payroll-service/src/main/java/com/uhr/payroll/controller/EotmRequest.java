package com.uhr.payroll.controller;

import java.util.UUID;

public record EotmRequest(
    UUID companyId,
    UUID employeeId,
    Integer month,
    Integer year,
    String bonusType,
    Double bonusAmount,
    Double bonusPercentage,
    Boolean isTaxable,
    String reason,
    UUID selectedBy
) {}
