package com.uhr.attendance.controller;

import java.util.UUID;

public record CheckInRequest(UUID employeeId, String method, String location, String ip) {}
