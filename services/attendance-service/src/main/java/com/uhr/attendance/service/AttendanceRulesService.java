package com.uhr.attendance.service;

import com.uhr.attendance.entity.*;
import com.uhr.attendance.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AttendanceRulesService {

    private final ShiftRepository shiftRepo;
    private final ShiftAssignmentRepository shiftAssignRepo;
    private final OvertimeRuleRepository overtimeRepo;
    private final LatePolicyRepository latePolicyRepo;

    // ============ Shifts ============
    public List<Shift> listShifts() { return shiftRepo.findByIsActiveTrue(); }
    public Shift createShift(Shift s) { return shiftRepo.save(s); }
    public Shift updateShift(UUID id, Shift s) {
        Shift existing = shiftRepo.findById(id).orElseThrow(() -> new IllegalArgumentException("Shift not found"));
        existing.setName(s.getName());
        existing.setStartTime(s.getStartTime());
        existing.setEndTime(s.getEndTime());
        existing.setGracePeriodMinutes(s.getGracePeriodMinutes());
        existing.setBreakDurationMinutes(s.getBreakDurationMinutes());
        existing.setMinimumWorkingHours(s.getMinimumWorkingHours());
        existing.setHalfDayThreshold(s.getHalfDayThreshold());
        existing.setOvertimeRule(s.getOvertimeRule());
        existing.setIsActive(s.getIsActive() != null ? s.getIsActive() : true);
        return shiftRepo.save(existing);
    }
    public void deleteShift(UUID id) {
        Shift s = shiftRepo.findById(id).orElseThrow(() -> new IllegalArgumentException("Shift not found"));
        s.setIsActive(false);
        shiftRepo.save(s);
    }

    // ============ Shift assignments ============
    public List<ShiftAssignment> listAssignmentsForEmployee(UUID employeeId) {
        return shiftAssignRepo.findByEmployeeIdOrderByEffectiveFromDesc(employeeId);
    }
    @Transactional
    public ShiftAssignment assignShift(ShiftAssignment sa) {
        // close any open-ended prior assignment
        List<ShiftAssignment> open = shiftAssignRepo.findActiveForEmployeeOnDate(sa.getEmployeeId(), sa.getEffectiveFrom().minusDays(1));
        for (ShiftAssignment existing : open) {
            if (existing.getEffectiveTo() == null) {
                existing.setEffectiveTo(sa.getEffectiveFrom().minusDays(1));
                shiftAssignRepo.save(existing);
            }
        }
        return shiftAssignRepo.save(sa);
    }
    public void revokeAssignment(UUID id) {
        shiftAssignRepo.deleteById(id);
    }

    // ============ Overtime rules ============
    public List<OvertimeRule> listOvertimeRules() { return overtimeRepo.findByIsActiveTrue(); }
    public OvertimeRule createOvertimeRule(OvertimeRule r) { return overtimeRepo.save(r); }
    public OvertimeRule updateOvertimeRule(UUID id, OvertimeRule r) {
        OvertimeRule existing = overtimeRepo.findById(id).orElseThrow(() -> new IllegalArgumentException("Overtime rule not found"));
        existing.setName(r.getName());
        existing.setRuleType(r.getRuleType());
        existing.setFlatRatePerHr(r.getFlatRatePerHr());
        existing.setMultiplier(r.getMultiplier());
        existing.setDailyCapMinutes(r.getDailyCapMinutes());
        existing.setWeeklyCapMinutes(r.getWeeklyCapMinutes());
        existing.setRequiresApproval(r.getRequiresApproval());
        existing.setIsActive(r.getIsActive() != null ? r.getIsActive() : true);
        return overtimeRepo.save(existing);
    }
    public void deleteOvertimeRule(UUID id) { overtimeRepo.deleteById(id); }

    // ============ Late policies ============
    public List<LatePolicy> listLatePolicies() { return latePolicyRepo.findByIsActiveTrue(); }
    public LatePolicy createLatePolicy(LatePolicy p) { return latePolicyRepo.save(p); }
    public LatePolicy updateLatePolicy(UUID id, LatePolicy p) {
        LatePolicy existing = latePolicyRepo.findById(id).orElseThrow(() -> new IllegalArgumentException("Late policy not found"));
        existing.setName(p.getName());
        existing.setGraceMinutes(p.getGraceMinutes());
        existing.setPenaltyPerOccurrence(p.getPenaltyPerOccurrence());
        existing.setMaxOccurrencesPerMonth(p.getMaxOccurrencesPerMonth());
        existing.setIsActive(p.getIsActive() != null ? p.getIsActive() : true);
        return latePolicyRepo.save(existing);
    }
    public void deleteLatePolicy(UUID id) { latePolicyRepo.deleteById(id); }

    // ============ Apply late check (called from AttendanceService.checkIn) ============
    /**
     * Returns the number of minutes the check-in is late after grace period.
     * 0 if on-time. Reads the first active late policy for company.
     */
    public int computeLateMinutes(UUID companyId, java.time.LocalTime shiftStart, java.time.LocalTime checkIn) {
        if (shiftStart == null || checkIn == null) return 0;
        int grace = 15;
        if (companyId != null) {
            for (LatePolicy p : latePolicyRepo.findByCompanyId(companyId)) {
                if (Boolean.TRUE.equals(p.getIsActive()) && p.getGraceMinutes() != null) {
                    grace = p.getGraceMinutes();
                    break;
                }
            }
        }
        long minutesLate = java.time.Duration.between(shiftStart, checkIn).toMinutes();
        long adjusted = minutesLate - grace;
        return Math.max(0, (int) adjusted);
    }
}
