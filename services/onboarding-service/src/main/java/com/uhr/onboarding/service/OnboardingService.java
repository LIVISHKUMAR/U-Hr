package com.uhr.onboarding.service;

import com.uhr.onboarding.entity.DocumentVerification;
import com.uhr.onboarding.entity.OnboardingRecord;
import com.uhr.onboarding.entity.OnboardingTask;
import com.uhr.onboarding.repository.DocumentVerificationRepository;
import com.uhr.onboarding.repository.OnboardingRecordRepository;
import com.uhr.onboarding.repository.OnboardingTaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OnboardingService {

    private final OnboardingRecordRepository recordRepo;
    private final OnboardingTaskRepository taskRepo;
    private final DocumentVerificationRepository docRepo;

    public List<OnboardingRecord> getRecords(UUID companyId) {
        return recordRepo.findByCompanyId(companyId);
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
        createDefaultTasks(saved);
        return saved;
    }

    @Transactional
    public OnboardingRecord updateStage(UUID id, String stage) {
        OnboardingRecord record = getRecord(id);
        record.setStage(stage);
        return recordRepo.save(record);
    }

    @Transactional
    public OnboardingRecord completeOnboarding(UUID id) {
        OnboardingRecord record = getRecord(id);
        record.setStatus("COMPLETED");
        record.setConfirmationDate(LocalDate.now());
        return recordRepo.save(record);
    }

    public List<OnboardingTask> getTasks(UUID recordId) {
        return taskRepo.findByOnboardingRecordId(recordId);
    }

    @Transactional
    public OnboardingTask createTask(OnboardingTask task) {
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
        doc.setRemarks(remarks);
        return docRepo.save(doc);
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
        for (String[] task : defaultTasks) {
            OnboardingTask t = new OnboardingTask();
            t.setOnboardingRecordId(record.getId());
            t.setTaskName(task[0]);
            t.setDepartment(task[1]);
            t.setAssignedTo(task[1]);
            t.setDueDate(LocalDate.now().plusDays(7));
            t.setStatus("PENDING");
            taskRepo.save(t);
        }
    }
}
