package com.uhr.notification.dto;

import java.util.Map;
import java.util.UUID;

public record InAppNotificationRequest(
        UUID recipientId,
        String title,
        String body,
        String category,
        String priority,
        String icon,
        String link,
        String sourceService,
        String sourceEntity,
        UUID sourceId,
        Map<String, Object> metadata
) {}
