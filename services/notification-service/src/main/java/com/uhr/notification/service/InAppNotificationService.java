package com.uhr.notification.service;

import com.uhr.notification.dto.InAppNotificationRequest;
import com.uhr.notification.entity.InAppNotification;
import com.uhr.notification.repository.InAppNotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class InAppNotificationService {

    private final InAppNotificationRepository repo;

    @Transactional
    public InAppNotification create(InAppNotificationRequest req) {
        InAppNotification n = new InAppNotification();
        n.setRecipientId(req.recipientId());
        n.setTitle(req.title() == null ? "Notification" : req.title());
        n.setBody(req.body());
        n.setCategory(req.category() == null ? "INFO" : req.category().toUpperCase());
        n.setPriority(req.priority() == null ? "NORMAL" : req.priority().toUpperCase());
        n.setIcon(req.icon());
        n.setLink(req.link());
        n.setSourceService(req.sourceService());
        n.setSourceEntity(req.sourceEntity());
        n.setSourceId(req.sourceId());
        n.setDeliveredAt(LocalDateTime.now());
        InAppNotification saved = repo.save(n);
        log.debug("In-app notification persisted for {}: {}", req.recipientId(), saved.getTitle());
        return saved;
    }

    public List<InAppNotification> listForUser(UUID userId) {
        return repo.findByRecipientIdOrderByDeliveredAtDesc(userId);
    }

    public List<InAppNotification> listUnread(UUID userId) {
        return repo.findUnread(userId);
    }

    public long unreadCount(UUID userId) {
        return repo.countByRecipientIdAndIsReadFalse(userId);
    }

    @Transactional
    public InAppNotification markRead(UUID id) {
        InAppNotification n = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Notification not found"));
        if (Boolean.FALSE.equals(n.getIsRead())) {
            n.setIsRead(true);
            n.setReadAt(LocalDateTime.now());
            return repo.save(n);
        }
        return n;
    }

    @Transactional
    public int markAllRead(UUID userId) {
        return repo.markAllRead(userId, LocalDateTime.now());
    }

    @Transactional
    public void delete(UUID id) {
        repo.deleteById(id);
    }
}
