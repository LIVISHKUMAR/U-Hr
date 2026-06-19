package com.uhr.attendance.service;

import com.uhr.attendance.dto.RegularizationRequest;
import com.uhr.attendance.entity.AttendanceRecord;
import com.uhr.attendance.entity.AttendanceRegularization;
import com.uhr.attendance.entity.Shift;
import com.uhr.attendance.integration.ApprovalClient;
import com.uhr.attendance.repository.AttendanceRecordRepository;
import com.uhr.attendance.repository.AttendanceRegularizationRepository;
import com.uhr.attendance.repository.ShiftRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class RegularizationService {

    private final AttendanceRegularizationRepository repo;
    private final AttendanceRecordRepository attendanceRepo;
    private final ShiftRepository shiftRepo;
    private final ApprovalClient approvalClient;

    public List<AttendanceRegularization> findByEmployee(UUID employeeId) {
        return repo.findByEmployeeIdOrderByCreatedAtDesc(employeeId);
    }

    public List<AttendanceRegularization> findByStatus(String status) {
        return repo.findByStatus(status);
    }

    public AttendanceRegularization findById(UUID id) {
        return repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Regularization not found"));
    }

    @Transactional
    public AttendanceRegularization submit(RegularizationRequest req, UUID requestedBy, HttpServletRequest httpReq) {
        AttendanceRegularization reg = new AttendanceRegularization();
        reg.setEmployeeId(req.employeeId());
        reg.setAttendanceDate(req.attendanceDate());
        reg.setRequestedCheckIn(req.requestedCheckIn());
        reg.setRequestedCheckOut(req.requestedCheckOut());
        reg.setReason(req.reason());
        reg.setRequestedBy(requestedBy);
        reg.setStatus("PENDING");

        AttendanceRecord existing = attendanceRepo
                .findByEmployeeIdAndAttendanceDate(req.employeeId(), req.attendanceDate())
                .orElse(null);
        if (existing != null) {
            reg.setActualCheckIn(existing.getCheckInTime() == null ? null
                    : existing.getAttendanceDate().atTime(existing.getCheckInTime()));
            reg.setActualCheckOut(existing.getCheckOutTime() == null ? null
                    : existing.getAttendanceDate().atTime(existing.getCheckOutTime()));
        }
        AttendanceRegularization saved = repo.save(reg);

        // Submit to approval-service
        String auth = httpReq == null ? null : httpReq.getHeader("Authorization");
        UUID approvalId = approvalClient.submitRegularization(saved, auth);
        if (approvalId != null) {
            saved.setApprovalRequestId(approvalId);
            repo.save(saved);
        }
        return saved;
    }

    @Transactional
    public AttendanceRegularization approve(UUID id, UUID approverId, String comment, HttpServletRequest httpReq) {
        AttendanceRegularization reg = findById(id);
        if (!"PENDING".equals(reg.getStatus())) {
            throw new RuntimeException("Only PENDING regularizations can be approved");
        }
        reg.setStatus("APPROVED");
        reg.setApproverId(approverId);
        reg.setApproverComment(comment);
        reg.setApprovedAt(LocalDateTime.now());

        // Apply the change to the underlying attendance record
        AttendanceRecord record = attendanceRepo
                .findByEmployeeIdAndAttendanceDate(reg.getEmployeeId(), reg.getAttendanceDate())
                .orElseGet(() -> {
                    AttendanceRecord r = new AttendanceRecord();
                    r.setEmployeeId(reg.getEmployeeId());
                    r.setAttendanceDate(reg.getAttendanceDate());
                    r.setStatus("PRESENT");
                    return r;
                });
        if (reg.getRequestedCheckIn() != null) {
            record.setCheckInTime(reg.getRequestedCheckIn().toLocalTime());
            record.setCheckInMethod("REGULARIZED");
        }
        if (reg.getRequestedCheckOut() != null) {
            record.setCheckOutTime(reg.getRequestedCheckOut().toLocalTime());
            record.setCheckOutMethod("REGULARIZED");
        }
        if (record.getCheckInTime() != null && record.getCheckOutTime() != null) {
            Duration d = Duration.between(
                    record.getAttendanceDate().atTime(record.getCheckInTime()),
                    record.getAttendanceDate().atTime(record.getCheckOutTime()));
            record.setWorkingHours(d.toMinutes() / 60.0);
        }
        record.setIsRegularized(true);
        record.setRegularizationId(reg.getId());
        applyLateCheck(record);
        attendanceRepo.save(record);

        if (reg.getApprovalRequestId() != null) {
            String auth = httpReq == null ? null : httpReq.getHeader("Authorization");
            approvalClient.recordDecision(reg.getApprovalRequestId(), "APPROVED", comment, auth);
        }
        return repo.save(reg);
    }

    @Transactional
    public AttendanceRegularization reject(UUID id, UUID approverId, String reason, HttpServletRequest httpReq) {
        AttendanceRegularization reg = findById(id);
        if (!"PENDING".equals(reg.getStatus())) {
            throw new RuntimeException("Only PENDING regularizations can be rejected");
        }
        reg.setStatus("REJECTED");
        reg.setApproverId(approverId);
        reg.setApproverComment(reason);
        reg.setApprovedAt(LocalDateTime.now());
        if (reg.getApprovalRequestId() != null) {
            String auth = httpReq == null ? null : httpReq.getHeader("Authorization");
            approvalClient.recordDecision(reg.getApprovalRequestId(), "REJECTED", reason, auth);
        }
        return repo.save(reg);
    }

    @Transactional
    public AttendanceRegularization cancel(UUID id) {
        AttendanceRegularization reg = findById(id);
        if ("APPROVED".equals(reg.getStatus()) || "PENDING".equals(reg.getStatus())) {
            reg.setStatus("CANCELLED");
        }
        return repo.save(reg);
    }

    /**
     * Apply late/OT heuristics to a record, looking up the assigned shift.
     * Public so AttendanceService.checkIn/checkOut can reuse it.
     */
    public void applyLateCheck(AttendanceRecord record) {
        if (record.getCheckInTime() == null) return;
        if (record.getShiftId() == null) {
            record.setIsLate(false);
            return;
        }
        Shift shift = shiftRepo.findById(record.getShiftId()).orElse(null);
        if (shift == null || shift.getStartTime() == null) {
            record.setIsLate(false);
            return;
        }
        LocalTime grace = shift.getStartTime().plusMinutes(
                shift.getGracePeriodMinutes() == null ? 0 : shift.getGracePeriodMinutes());
        record.setIsLate(record.getCheckInTime().isAfter(grace));
        if (shift.getMinimumWorkingHours() != null && record.getWorkingHours() != null
                && record.getWorkingHours() > shift.getMinimumWorkingHours()) {
            record.setOvertimeHours(record.getWorkingHours() - shift.getMinimumWorkingHours());
        }
    }
}
