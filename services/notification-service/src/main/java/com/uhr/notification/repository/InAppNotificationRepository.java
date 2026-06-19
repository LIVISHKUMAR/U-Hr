package com.uhr.notification.repository;

import com.uhr.notification.entity.InAppNotification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface InAppNotificationRepository extends JpaRepository<InAppNotification, UUID> {

    List<InAppNotification> findByRecipientIdOrderByDeliveredAtDesc(UUID recipientId);

    @Query("SELECT n FROM InAppNotification n WHERE n.recipientId = :recipientId AND n.isRead = false ORDER BY n.deliveredAt DESC")
    List<InAppNotification> findUnread(@Param("recipientId") UUID recipientId);

    long countByRecipientIdAndIsReadFalse(UUID recipientId);

    @Modifying
    @Query("UPDATE InAppNotification n SET n.isRead = true, n.readAt = :readAt WHERE n.recipientId = :recipientId AND n.isRead = false")
    int markAllRead(@Param("recipientId") UUID recipientId, @Param("readAt") LocalDateTime readAt);
}
