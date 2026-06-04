package com.uhr.separation.service;
import com.uhr.separation.entity.ClearanceItem;
import com.uhr.separation.entity.ExitInterview;
import com.uhr.separation.entity.Separation;
import com.uhr.separation.repository.ClearanceItemRepository;
import com.uhr.separation.repository.ExitInterviewRepository;
import com.uhr.separation.repository.SeparationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;
@Service
@RequiredArgsConstructor
public class SeparationService {
    private final SeparationRepository separationRepo;
    private final ClearanceItemRepository clearanceRepo;
    private final ExitInterviewRepository exitInterviewRepo;

    public List<Separation> findAll(UUID companyId) {
        return separationRepo.findByCompanyIdOrderByCreatedAtDesc(companyId);
    }
    public Separation findById(UUID id) {
        return separationRepo.findById(id).orElseThrow(() -> new RuntimeException("Separation not found"));
    }
    @Transactional
    public Separation create(Separation separation) {
        separation.setStatus("PENDING");
        return separationRepo.save(separation);
    }
    @Transactional
    public Separation update(UUID id, Separation updated) {
        Separation existing = findById(id);
        existing.setType(updated.getType());
        existing.setNoticePeriodStart(updated.getNoticePeriodStart());
        existing.setNoticePeriodEnd(updated.getNoticePeriodEnd());
        existing.setLastWorkingDay(updated.getLastWorkingDay());
        existing.setReason(updated.getReason());
        existing.setNoticePeriodBuyout(updated.isNoticePeriodBuyout());
        existing.setBuyoutAmount(updated.getBuyoutAmount());
        return separationRepo.save(existing);
    }
    @Transactional
    public Separation updateStatus(UUID id, String status) {
        Separation existing = findById(id);
        existing.setStatus(status);
        return separationRepo.save(existing);
    }
    public double calculateFnF(UUID separationId) {
        return 0.0;
    }

    public List<ClearanceItem> getClearanceItems(UUID separationId) {
        return clearanceRepo.findBySeparationId(separationId);
    }
    @Transactional
    public ClearanceItem addClearanceItem(ClearanceItem item) {
        return clearanceRepo.save(item);
    }
    @Transactional
    public ClearanceItem updateClearanceItem(UUID itemId, ClearanceItem updated) {
        ClearanceItem existing = clearanceRepo.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Clearance item not found"));
        existing.setDepartment(updated.getDepartment());
        existing.setTask(updated.getTask());
        existing.setCompleted(updated.isCompleted());
        existing.setCompletedBy(updated.getCompletedBy());
        existing.setCompletedAt(updated.getCompletedAt());
        existing.setNotes(updated.getNotes());
        return clearanceRepo.save(existing);
    }
    @Transactional
    public ClearanceItem markClearanceCompleted(UUID itemId, UUID userId) {
        ClearanceItem existing = clearanceRepo.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Clearance item not found"));
        existing.setCompleted(true);
        existing.setCompletedBy(userId);
        existing.setCompletedAt(java.time.LocalDate.now());
        return clearanceRepo.save(existing);
    }

    public List<ExitInterview> getExitInterviews(UUID separationId) {
        return exitInterviewRepo.findBySeparationId(separationId);
    }
    @Transactional
    public ExitInterview conductExitInterview(ExitInterview interview) {
        if (interview.getConductedAt() == null) {
            interview.setConductedAt(java.time.LocalDateTime.now());
        }
        return exitInterviewRepo.save(interview);
    }
}
