package com.uhr.employee.repository;

import com.uhr.employee.entity.WebhookEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface WebhookEventRepository extends JpaRepository<WebhookEvent, UUID> {
  List<WebhookEvent> findBySubscriptionIdOrderByCreatedAtDesc(UUID subscriptionId);
  List<WebhookEvent> findByStatus(String status);
  long countBySubscriptionIdAndStatus(UUID subscriptionId, String status);
}
