package com.uhr.employee.service;

import com.uhr.employee.entity.*;
import com.uhr.employee.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DocumentService {

    private final DocumentRepository docRepo;
    private final DocumentVersionRepository versionRepo;
    private final DocumentAccessRepository accessRepo;
    private final DocumentAuditLogRepository auditRepo;

    // ============ Documents ============
    public List<Document> list(UUID companyId, String status) {
        if (companyId != null && status != null)  return docRepo.findByCompanyIdAndStatus(companyId, status);
        if (companyId != null)                    return docRepo.findByCompanyIdAndStatus(companyId, "ACTIVE");
        if (status != null)                       return docRepo.findAll().stream().filter(d -> status.equals(d.getStatus())).toList();
        return docRepo.findAll();
    }

    public List<Document> listForOwner(UUID ownerEmployeeId) {
        return docRepo.findByOwnerEmployeeIdAndStatus(ownerEmployeeId, "ACTIVE");
    }

    public Document get(UUID id) { return docRepo.findById(id).orElseThrow(() -> new IllegalArgumentException("Document not found")); }

    @Transactional
    public Document create(Document doc, UUID actorEmployeeId) {
        if (doc.getCurrentVersion() == null) doc.setCurrentVersion(1);
        if (doc.getStatus() == null) doc.setStatus("ACTIVE");
        if (doc.getStorageProvider() == null) doc.setStorageProvider("LOCAL");
        if (doc.getIsConfidential() == null) doc.setIsConfidential(false);
        Document saved = docRepo.save(doc);
        // create the first version row
        DocumentVersion v = new DocumentVersion();
        v.setDocumentId(saved.getId());
        v.setVersionNumber(1);
        v.setStoragePath(saved.getStoragePath() != null ? saved.getStoragePath() : "local://" + saved.getId());
        v.setFileName(saved.getName());
        v.setContentType(saved.getContentType());
        v.setSizeBytes(saved.getSizeBytes());
        v.setChangeNote("Initial version");
        v.setUploadedBy(actorEmployeeId);
        versionRepo.save(v);
        audit(saved.getId(), actorEmployeeId, "CREATED", Map.of("name", saved.getName()));
        return saved;
    }

    @Transactional
    public Document update(UUID id, Document patch, UUID actorEmployeeId) {
        Document d = get(id);
        if (patch.getName() != null) d.setName(patch.getName());
        if (patch.getDescription() != null) d.setDescription(patch.getDescription());
        if (patch.getCategory() != null) d.setCategory(patch.getCategory());
        if (patch.getExpiryDate() != null) d.setExpiryDate(patch.getExpiryDate());
        if (patch.getRetentionUntil() != null) d.setRetentionUntil(patch.getRetentionUntil());
        if (patch.getIsConfidential() != null) d.setIsConfidential(patch.getIsConfidential());
        if (patch.getTags() != null) d.setTags(patch.getTags());
        Document saved = docRepo.save(d);
        audit(id, actorEmployeeId, "UPDATED", null);
        return saved;
    }

    @Transactional
    public DocumentVersion addVersion(UUID documentId, DocumentVersion v, UUID actorEmployeeId) {
        Document d = get(documentId);
        int next = d.getCurrentVersion() + 1;
        v.setDocumentId(documentId);
        v.setVersionNumber(next);
        DocumentVersion saved = versionRepo.save(v);
        d.setCurrentVersion(next);
        d.setStoragePath(saved.getStoragePath());
        d.setContentType(saved.getContentType());
        d.setSizeBytes(saved.getSizeBytes());
        docRepo.save(d);
        audit(documentId, actorEmployeeId, "NEW_VERSION", Map.of("versionNumber", next));
        return saved;
    }

    public List<DocumentVersion> listVersions(UUID documentId) {
        return versionRepo.findByDocumentIdOrderByVersionNumberDesc(documentId);
    }

    @Transactional
    public void archive(UUID id, UUID actorEmployeeId) {
        Document d = get(id);
        d.setStatus("ARCHIVED");
        docRepo.save(d);
        audit(id, actorEmployeeId, "ARCHIVED", null);
    }

    @Transactional
    public void delete(UUID id, UUID actorEmployeeId) {
        Document d = get(id);
        d.setStatus("DELETED");
        docRepo.save(d);
        audit(id, actorEmployeeId, "DELETED", null);
    }

    // ============ Access ============
    public List<DocumentAccess> listAccess(UUID documentId) { return accessRepo.findByDocumentId(documentId); }
    public List<DocumentAccess> listAccessForUser(UUID employeeId) { return accessRepo.findByAccessorEmployeeId(employeeId); }

    @Transactional
    public DocumentAccess grantAccess(DocumentAccess a, UUID grantedBy) {
        a.setGrantedBy(grantedBy);
        DocumentAccess saved = accessRepo.save(a);
        audit(a.getDocumentId(), grantedBy, "ACCESS_GRANTED",
              Map.of("employeeId", String.valueOf(a.getAccessorEmployeeId()),
                     "role", String.valueOf(a.getAccessorRole()),
                     "type", a.getAccessType()));
        return saved;
    }

    @Transactional
    public void revokeAccess(UUID documentId, UUID employeeId, UUID actor) {
        accessRepo.deleteByDocumentIdAndAccessorEmployeeId(documentId, employeeId);
        audit(documentId, actor, "ACCESS_REVOKED", Map.of("employeeId", String.valueOf(employeeId)));
    }

    // ============ Audit ============
    public List<DocumentAuditLog> auditForDocument(UUID documentId) { return auditRepo.findByDocumentIdOrderByOccurredAtDesc(documentId); }

    private void audit(UUID documentId, UUID actor, String action, Map<String, Object> details) {
        DocumentAuditLog log = new DocumentAuditLog();
        log.setDocumentId(documentId);
        log.setActorEmployeeId(actor);
        log.setAction(action);
        log.setDetails(details);
        auditRepo.save(log);
    }

    // ============ Expiry scanner (called from scheduled job or admin "Scan" button) ============
    public List<Document> findExpiringWithin(int days) {
        return docRepo.findExpiringBefore(LocalDate.now().plusDays(days));
    }
}
