package com.uhr.attendance.controller;

import java.util.UUID;

public record CheckOutRequest(UUID employeeId, String method, String location, String ip) {}
