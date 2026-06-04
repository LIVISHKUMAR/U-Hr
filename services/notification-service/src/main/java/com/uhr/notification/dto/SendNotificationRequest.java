package com.uhr.notification.dto;

import java.util.Map;

public record SendNotificationRequest(
    String recipientType,
    String recipientId,
    String recipientEmail,
    String recipientPhone,
    String channel,
    String templateKey,
    Map<String, String> variables
) {}
