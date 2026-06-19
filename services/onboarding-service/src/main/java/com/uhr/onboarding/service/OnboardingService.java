package com.uhr.onboarding.service;

import com.uhr.onboarding.entity.DocumentVerification;
import com.uhr.onboarding.entity.OnboardingRecord;
import com.uhr.onboarding.entity.OnboardingTask;
import com.uhr.onboarding.entity.OnboardingTaskTemplate;
import com.uhr.onboarding.repository.DocumentVerificationRepository;
import com.uhr.onboarding.repository.OnboardingRecordRepository;
import com.uhr.onboarding.repository.OnboardingTaskRepository;
import com.uhr.onboarding.repository.OnboardingTaskTemplateRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class OnboardingService {

    private final OnboardingRecordRepository recordRepo;
    private final OnboardingTaskRepository taskRepo;
    private final DocumentVerificationRepository docRepo;
    private final OnboardingTaskTemplateRepository templateRepo;

    public List<OnboardingRecord> getRecords(UUID companyId) {
        return recordRepo.findByCompanyId(companyId);
    }

    public List<OnboardingRecord> getRecordsByStatus(UUID companyId, String status) {
        return recordRepo.findByStatus(status);
    }

    public OnboardingRecord getRecord(UUID id) {
        return recordRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Onboarding record not found"));
    }

    @Transactional
    public OnboardingRecord createRecord(OnboardingRecord record) {
        record.setStage("PRE_JOINING");
        record.setStatus("PRE_JOINING");
        OnboardingRecord saved = recordRepo.save(record);
        createTasksFromTemplates(saved);
        return saved;
    }

    @Transactional
    public OnboardingRecord updateRecord(UUID id, OnboardingRecord updates) {
        OnboardingRecord record = getRecord(id);
        if (updates.getJoiningDate() != null) record.setJoiningDate(updates.getJoiningDate());
        if (updates.getEmploymentType() != null) record.setEmploymentType(updates.getEmploymentType());
        if (updates.getWorkLocation() != null) record.setWorkLocation(updates.getWorkLocation());
        if (updates.getReportingManagerId() != null) record.setReportingManagerId(updates.getReportingManagerId());
        if (updates.getHrPartnerId() != null) record.setHrPartnerId(updates.getHrPartnerId());
        if (updates.getBuddyId() != null) record.setBuddyId(updates.getBuddyId());
        if (updates.getNotes() != null) record.setNotes(updates.getNotes());
        return recordRepo.save(record);
    }

    @Transactional
    public OnboardingRecord updateStage(UUID id, String stage) {
        OnboardingRecord record = getRecord(id);
        record.setStage(stage);
        record.setStatus(stage);
        if ("DAY_1".equals(stage)) {
            record.setOrientationCompleted(true);
        }
        return recordRepo.save(record);
    }

    @Transactional
    public OnboardingRecord completeOnboarding(UUID id) {
        OnboardingRecord record = getRecord(id);
        record.setStatus("COMPLETED");
        record.setStage("COMPLETED");
        record.setConfirmationDate(LocalDate.now());
        return recordRepo.save(record);
    }

    @Transactional
    public void deleteRecord(UUID id) {
        recordRepo.deleteById(id);
    }

    @Transactional
    public Map<String, Object> getChecklistProgress(UUID recordId) {
        List<OnboardingTask> tasks = taskRepo.findByOnboardingRecordId(recordId);
        int total = tasks.size();
        int completed = (int) tasks.stream().filter(t -> "COMPLETED".equals(t.getStatus())).count();
        int overdue = (int) tasks.stream()
                .filter(t -> !"COMPLETED".equals(t.getStatus()) && t.getDueDate() != null && t.getDueDate().isBefore(LocalDate.now()))
                .count();
        double percent = total > 0 ? Math.round(completed * 100.0 / total) : 0;
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("recordId", recordId);
        result.put("total", total);
        result.put("completed", completed);
        result.put("pending", total - completed);
        result.put("overdue", overdue);
        result.put("percentComplete", percent);
        result.put("tasks", tasks);
        return result;
    }

    // --- Tasks ---

    public List<OnboardingTask> getTasks(UUID recordId) {
        return taskRepo.findByOnboardingRecordId(recordId);
    }

    @Transactional
    public OnboardingTask createTask(OnboardingTask task) {
        return taskRepo.save(task);
    }

    @Transactional
    public OnboardingTask updateTask(UUID taskId, OnboardingTask updates) {
        OnboardingTask task = taskRepo.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found"));
        if (updates.getTaskName() != null) task.setTaskName(updates.getTaskName());
        if (updates.getAssignedTo() != null) task.setAssignedTo(updates.getAssignedTo());
        if (updates.getDepartment() != null) task.setDepartment(updates.getDepartment());
        if (updates.getDueDate() != null) task.setDueDate(updates.getDueDate());
        if (updates.getNotes() != null) task.setNotes(updates.getNotes());
        if (updates.getPriority() != null) task.setPriority(updates.getPriority());
        if (updates.getSortOrder() != null) task.setSortOrder(updates.getSortOrder());
        return taskRepo.save(task);
    }

    @Transactional
    public OnboardingTask completeTask(UUID taskId) {
        OnboardingTask task = taskRepo.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found"));
        task.setStatus("COMPLETED");
        task.setCompletedDate(LocalDate.now());
        return taskRepo.save(task);
    }

    @Transactional
    public void deleteTask(UUID taskId) {
        taskRepo.deleteById(taskId);
    }

    // --- Documents ---

    public List<DocumentVerification> getDocuments(UUID recordId) {
        return docRepo.findByOnboardingRecordId(recordId);
    }

    @Transactional
    public DocumentVerification uploadDocument(DocumentVerification doc) {
        return docRepo.save(doc);
    }

    @Transactional
    public DocumentVerification verifyDocument(UUID docId, String verifiedBy, String status, String remarks) {
        DocumentVerification doc = docRepo.findById(docId)
                .orElseThrow(() -> new RuntimeException("Document not found"));
        doc.setVerificationStatus(status);
        doc.setVerifiedBy(verifiedBy);
        doc.setVerifiedAt(LocalDateTime.now());
        if (remarks != null) doc.setRemarks(remarks);
        return docRepo.save(doc);
    }

    // --- Task Templates ---

    public List<OnboardingTaskTemplate> getTemplates(UUID companyId) {
        return templateRepo.findByCompanyIdAndIsActiveTrue(companyId);
    }

    public List<OnboardingTaskTemplate> getTemplatesByStage(UUID companyId, String stage) {
        return templateRepo.findByCompanyIdAndStageAndIsActiveTrue(companyId, stage);
    }

    @Transactional
    public OnboardingTaskTemplate createTemplate(OnboardingTaskTemplate template) {
        return templateRepo.save(template);
    }

    @Transactional
    public OnboardingTaskTemplate updateTemplate(UUID id, OnboardingTaskTemplate updates) {
        OnboardingTaskTemplate tmpl = templateRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Template not found"));
        if (updates.getName() != null) tmpl.setName(updates.getName());
        if (updates.getDescription() != null) tmpl.setDescription(updates.getDescription());
        if (updates.getStage() != null) tmpl.setStage(updates.getStage());
        if (updates.getDepartment() != null) tmpl.setDepartment(updates.getDepartment());
        if (updates.getAssignedRole() != null) tmpl.setAssignedRole(updates.getAssignedRole());
        if (updates.getDefaultDueDays() != null) tmpl.setDefaultDueDays(updates.getDefaultDueDays());
        if (updates.getSortOrder() != null) tmpl.setSortOrder(updates.getSortOrder());
        if (updates.getIsActive() != null) tmpl.setIsActive(updates.getIsActive());
        return templateRepo.save(tmpl);
    }

    @Transactional
    public void deleteTemplate(UUID id) {
        templateRepo.deleteById(id);
    }

    // --- Stats ---

    public Map<String, Object> getOnboardingStats(UUID companyId) {
        List<OnboardingRecord> all = recordRepo.findByCompanyId(companyId);
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("total", all.size());
        stats.put("active", all.stream().filter(r -> !"COMPLETED".equals(r.getStatus()) && !"CANCELLED".equals(r.getStatus())).count());
        stats.put("completed", all.stream().filter(r -> "COMPLETED".equals(r.getStatus())).count());
        stats.put("preJoining", all.stream().filter(r -> "PRE_JOINING".equals(r.getStatus())).count());
        stats.put("day1", all.stream().filter(r -> "DAY_1".equals(r.getStatus())).count());
        stats.put("probation", all.stream().filter(r -> "PROBATION".equals(r.getStatus())).count());
        return stats;
    }

    // --- Private helpers ---

    private void createTasksFromTemplates(OnboardingRecord record) {
        List<OnboardingTaskTemplate> templates = templateRepo.findByCompanyIdAndIsActiveTrue(record.getCompanyId());
        if (!templates.isEmpty()) {
            for (OnboardingTaskTemplate tmpl : templates) {
                OnboardingTask t = new OnboardingTask();
                t.setOnboardingRecordId(record.getId());
                t.setTemplateId(tmpl.getId());
                t.setTaskName(tmpl.getName());
                t.setDepartment(tmpl.getDepartment());
                t.setAssignedTo(tmpl.getAssignedRole());
                t.setDueDate(record.getJoiningDate() != null
                        ? record.getJoiningDate().plusDays(tmpl.getDefaultDueDays())
                        : LocalDate.now().plusDays(tmpl.getDefaultDueDays()));
                t.setPriority("MEDIUM");
                t.setSortOrder(tmpl.getSortOrder());
                t.setStatus("PENDING");
                taskRepo.save(t);
            }
        } else {
            createDefaultTasks(record);
        }
    }

    private void createDefaultTasks(OnboardingRecord record) {
        String[][] defaultTasks = {
            {"IT Equipment Setup", "IT"},
            {"System Access Creation", "IT"},
            {"Email Account Setup", "IT"},
            {"ID Card Issuance", "Admin"},
            {"Workstation Assignment", "Admin"},
            {"Welcome Kit Preparation", "Admin"},
            {"Policy Document Handover", "HR"},
            {"Bank Account Setup", "Finance"},
            {"Payroll Enrollment", "Finance"},
            {"Buddy Assignment", "HR"}
        };
        for (int i = 0; i < defaultTasks.length; i++) {
            OnboardingTask t = new OnboardingTask();
            t.setOnboardingRecordId(record.getId());
            t.setTaskName(defaultTasks[i][0]);
            t.setDepartment(defaultTasks[i][1]);
            t.setAssignedTo(defaultTasks[i][1]);
            t.setDueDate(record.getJoiningDate() != null
                    ? record.getJoiningDate().plusDays(7)
                    : LocalDate.now().plusDays(7));
            t.setStatus("PENDING");
            t.setPriority("MEDIUM");
            t.setSortOrder(i);
            taskRepo.save(t);
        }
    }
}
