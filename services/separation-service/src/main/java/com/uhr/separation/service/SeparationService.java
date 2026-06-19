package com.uhr.separation.service;

import com.uhr.separation.entity.ClearanceItem;
import com.uhr.separation.entity.ExitInterview;
import com.uhr.separation.entity.FinalSettlement;
import com.uhr.separation.entity.Separation;
import com.uhr.separation.repository.ClearanceItemRepository;
import com.uhr.separation.repository.ExitInterviewRepository;
import com.uhr.separation.repository.FinalSettlementRepository;
import com.uhr.separation.repository.SeparationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class SeparationService {

    private final SeparationRepository separationRepo;
    private final ClearanceItemRepository clearanceRepo;
    private final ExitInterviewRepository exitInterviewRepo;
    private final FinalSettlementRepository fnfRepo;

    // --- Separation Records ---

    public List<Separation> findAll(UUID companyId) {
        return separationRepo.findByCompanyIdOrderByCreatedAtDesc(companyId);
    }

    public List<Separation> findByStatus(UUID companyId, String status) {
        return separationRepo.findByCompanyIdAndStatus(companyId, status);
    }

    public Separation findById(UUID id) {
        return separationRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Separation not found"));
    }

    @Transactional
    public Separation create(Separation separation) {
        separation.setStatus("PENDING");
        Separation saved = separationRepo.save(separation);
        createDefaultClearanceItems(saved);
        return saved;
    }

    @Transactional
    public Separation update(UUID id, Separation updated) {
        Separation existing = findById(id);
        if (updated.getType() != null) existing.setType(updated.getType());
        if (updated.getReason() != null) existing.setReason(updated.getReason());
        if (updated.getNoticePeriodStart() != null) existing.setNoticePeriodStart(updated.getNoticePeriodStart());
        if (updated.getNoticePeriodEnd() != null) existing.setNoticePeriodEnd(updated.getNoticePeriodEnd());
        if (updated.getLastWorkingDay() != null) existing.setLastWorkingDay(updated.getLastWorkingDay());
        existing.setNoticePeriodBuyout(updated.isNoticePeriodBuyout());
        if (updated.getBuyoutAmount() != null) existing.setBuyoutAmount(updated.getBuyoutAmount());
        return separationRepo.save(existing);
    }

    @Transactional
    public Separation updateStatus(UUID id, String status) {
        Separation existing = findById(id);
        existing.setStatus(status);
        if ("APPROVED".equals(status)) {
            existing.setApprovedAt(LocalDateTime.now());
        }
        return separationRepo.save(existing);
    }

    @Transactional
    public void delete(UUID id) {
        separationRepo.deleteById(id);
    }

    // --- Clearance ---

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
        if (updated.getDepartment() != null) existing.setDepartment(updated.getDepartment());
        if (updated.getTask() != null) existing.setTask(updated.getTask());
        if (updated.getNotes() != null) existing.setNotes(updated.getNotes());
        return clearanceRepo.save(existing);
    }

    @Transactional
    public ClearanceItem markClearanceCompleted(UUID itemId, UUID userId) {
        ClearanceItem existing = clearanceRepo.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Clearance item not found"));
        existing.setCompleted(true);
        existing.setCompletedBy(userId);
        existing.setCompletedAt(LocalDate.now());
        return clearanceRepo.save(existing);
    }

    @Transactional
    public void deleteClearanceItem(UUID itemId) {
        clearanceRepo.deleteById(itemId);
    }

    // --- Exit Interviews ---

    public List<ExitInterview> getExitInterviews(UUID separationId) {
        return exitInterviewRepo.findBySeparationId(separationId);
    }

    @Transactional
    public ExitInterview conductExitInterview(ExitInterview interview) {
        if (interview.getConductedAt() == null) {
            interview.setConductedAt(LocalDateTime.now());
        }
        return exitInterviewRepo.save(interview);
    }

    // --- Final Settlement ---

    public List<FinalSettlement> getFnFBySeparation(UUID separationId) {
        return fnfRepo.findBySeparationId(separationId);
    }

    public FinalSettlement getFnFById(UUID id) {
        return fnfRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Final settlement not found"));
    }

    @Transactional
    public FinalSettlement calculateFnF(UUID separationId) {
        Separation sep = findById(separationId);
        FinalSettlement existing = fnfRepo.findBySeparationId(separationId).stream().findFirst().orElse(null);
        if (existing == null) {
            existing = new FinalSettlement();
            existing.setSeparationId(separationId);
            existing.setEmployeeId(sep.getEmployeeId());
            existing.setCompanyId(sep.getCompanyId());
        }
        existing.setLastWorkingDay(sep.getLastWorkingDay());

        int noticeDays = 0;
        if (sep.getNoticePeriodStart() != null && sep.getNoticePeriodEnd() != null) {
            noticeDays = (int) java.time.temporal.ChronoUnit.DAYS.between(sep.getNoticePeriodStart(), sep.getNoticePeriodEnd());
        }
        existing.setNoticePeriodDays(noticeDays);

        existing.setEarnedLeaveEncashment(noticeDays * 500.0);
        existing.setGratuityAmount(noticeDays > 180 ? noticeDays * 300.0 : 0.0);
        existing.setPfBalance(0.0);
        existing.setBonusAmount(0.0);
        existing.setDeductions(sep.isNoticePeriodBuyout() ? (sep.getBuyoutAmount() != null ? sep.getBuyoutAmount() : 0.0) : 0.0);
        existing.setNetAmount(
                existing.getEarnedLeaveEncashment()
                + existing.getGratuityAmount()
                + existing.getPfBalance()
                + existing.getBonusAmount()
                - existing.getDeductions()
        );
        existing.setStatus("CALCULATED");
        existing.setCalculatedAt(LocalDateTime.now());
        return fnfRepo.save(existing);
    }

    @Transactional
    public FinalSettlement approveFnF(UUID fnfId) {
        FinalSettlement fnf = getFnFById(fnfId);
        fnf.setStatus("APPROVED");
        fnf.setApprovedAt(LocalDateTime.now());
        return fnfRepo.save(fnf);
    }

    @Transactional
    public FinalSettlement markFnFPaid(UUID fnfId) {
        FinalSettlement fnf = getFnFById(fnfId);
        fnf.setStatus("PAID");
        fnf.setPaidAt(LocalDateTime.now());
        return fnfRepo.save(fnf);
    }

    // --- Stats ---

    public Map<String, Object> getStats(UUID companyId) {
        List<Separation> all = separationRepo.findByCompanyIdOrderByCreatedAtDesc(companyId);
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("total", all.size());
        stats.put("pending", all.stream().filter(s -> "PENDING".equals(s.getStatus())).count());
        stats.put("approved", all.stream().filter(s -> "APPROVED".equals(s.getStatus())).count());
        stats.put("cleared", all.stream().filter(s -> "CLEARED".equals(s.getStatus())).count());
        stats.put("thisMonth", all.stream().filter(s -> s.getCreatedAt() != null
                && s.getCreatedAt().toLocalDate().isAfter(LocalDate.now().minusDays(30))).count());
        stats.put("thisQuarter", all.stream().filter(s -> s.getCreatedAt() != null
                && s.getCreatedAt().toLocalDate().isAfter(LocalDate.now().minusDays(90))).count());
        long resignations = all.stream().filter(s -> "RESIGNATION".equals(s.getType())).count();
        long terminations = all.stream().filter(s -> "TERMINATION".equals(s.getType())).count();
        stats.put("resignations", resignations);
        stats.put("terminations", terminations);
        return stats;
    }

    // --- Helpers ---

    private void createDefaultClearanceItems(Separation separation) {
        String[][] defaults = {
            {"HR", "Return ID Card"},
            {"HR", "Return Company Assets"},
            {"IT", "Revoke System Access"},
            {"IT", "Return Laptop"},
            {"IT", "Return Mobile Phone"},
            {"Finance", "Clear Outstanding Dues"},
            {"Finance", "Return Credit Card"},
            {"Admin", "Return Parking Pass"},
            {"Admin", "Return Library Books"},
        };
        for (String[] item : defaults) {
            ClearanceItem c = new ClearanceItem();
            c.setSeparationId(separation.getId());
            c.setDepartment(item[0]);
            c.setTask(item[1]);
            c.setCompleted(false);
            clearanceRepo.save(c);
        }
    }
}
