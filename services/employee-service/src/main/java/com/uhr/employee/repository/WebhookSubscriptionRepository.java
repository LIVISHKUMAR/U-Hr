package com.uhr.employee.repository;

import com.uhr.employee.entity.WebhookSubscription;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface WebhookSubscriptionRepository extends JpaRepository<WebhookSubscription, UUID> {
  List<WebhookSubscription> findByCompanyIdAndIsActiveTrue(UUID companyId);
  List<WebhookSubscription> findByIsActiveTrue();
}
