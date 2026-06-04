package com.uhr.payroll.controller;
import java.util.UUID;
public record CalculateRequest(UUID companyId, Integer month, Integer year) {}
