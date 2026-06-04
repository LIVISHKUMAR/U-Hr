package com.uhr.notification.repository;

import com.uhr.notification.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, UUID> {
    List<Notification> findByRecipientId(String recipientId);
    List<Notification> findByStatus(String status);
    List<Notification> findByStatusAndRetryCountLessThan(String status, int maxRetries);
    List<Notification> findByChannelAndStatus(String channel, String status);
    List<Notification> findByCreatedAtBetween(LocalDateTime from, LocalDateTime to);
}
