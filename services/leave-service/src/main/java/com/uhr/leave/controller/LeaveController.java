package com.uhr.leave.controller;

import com.uhr.leave.dto.LeaveApplicationRequest;
import com.uhr.leave.dto.LeaveBalanceSummary;
import com.uhr.leave.dto.LeavePolicyEvaluationResult;
import com.uhr.leave.entity.*;
import com.uhr.leave.repository.LeaveApplicationRepository;
import com.uhr.leave.service.AccrualService;
import com.uhr.leave.service.HolidayService;
import com.uhr.leave.service.LeavePolicyService;
import com.uhr.leave.service.LeaveService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/leave")
@RequiredArgsConstructor
public class LeaveController {

    private final LeaveService service;
    private final HolidayService holidayService;
    private final LeavePolicyService policyService;
    private final AccrualService accrualService;
    private final LeaveApplicationRepository applicationRepo;

    // ---------------------- Leave Types ----------------------
    @GetMapping("/types")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<LeaveType>> listTypes() {
        return ResponseEntity.ok(service.findAllLeaveTypes());
    }

    @GetMapping("/types/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<LeaveType> getType(@PathVariable UUID id) {
        return ResponseEntity.ok(service.findLeaveTypeById(id));
    }

    @PostMapping("/types")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_ADMIN')")
    public ResponseEntity<LeaveType> createType(@RequestBody LeaveType type) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createLeaveType(type));
    }

    @PutMapping("/types/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_ADMIN')")
    public ResponseEntity<LeaveType> updateType(@PathVariable UUID id, @RequestBody LeaveType type) {
        return ResponseEntity.ok(service.updateLeaveType(id, type));
    }

    // ---------------------- Balances ----------------------
    @GetMapping("/balances")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<LeaveBalance>> getBalances(@RequestParam UUID employeeId,
                                                         @RequestParam(required = false) Integer year) {
        if (year != null) {
            return ResponseEntity.ok(service.getBalance(employeeId).stream()
                    .filter(b -> year.equals(b.getYear())).toList());
        }
        return ResponseEntity.ok(service.getBalance(employeeId));
    }

    @GetMapping("/balances/summary")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<LeaveBalanceSummary>> getBalanceSummary(@RequestParam UUID employeeId) {
        return ResponseEntity.ok(service.getBalanceSummary(employeeId));
    }

    // ---------------------- Applications ----------------------
    @GetMapping("/applications")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE','HR_ADMIN')")
    public ResponseEntity<List<LeaveApplication>> getApplications(@RequestParam UUID employeeId) {
        return ResponseEntity.ok(service.findByEmployee(employeeId));
    }

    @GetMapping("/applications/range")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE','HR_ADMIN')")
    public ResponseEntity<List<LeaveApplication>> getApplicationsInRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ResponseEntity.ok(service.findInDateRange(from, to));
    }

    @PostMapping("/applications")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<LeaveApplication> apply(@RequestBody LeaveApplication app) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.apply(app));
    }

    @PostMapping("/applications/v2")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<LeaveApplication> applyV2(@Valid @RequestBody LeaveApplicationRequest req,
                                                    HttpServletRequest httpReq) {
        String auth = httpReq.getHeader("Authorization");
        return ResponseEntity.status(HttpStatus.CREATED).body(service.applyFromRequest(req, auth));
    }

    @PutMapping("/applications/{id}/approve")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE','DEPARTMENT_MANAGER','MANAGER','HR_ADMIN')")
    public ResponseEntity<LeaveApplication> approve(@PathVariable UUID id, @RequestBody Map<String, Object> body) {
        UUID approverId = UUID.fromString(body.get("approverId").toString());
        String comment = body.getOrDefault("comment", "").toString();
        return ResponseEntity.ok(service.approve(id, approverId, comment));
    }

    @PutMapping("/applications/{id}/reject")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE','DEPARTMENT_MANAGER','MANAGER','HR_ADMIN')")
    public ResponseEntity<LeaveApplication> reject(@PathVariable UUID id, @RequestBody Map<String, Object> body) {
        UUID approverId = UUID.fromString(body.get("approverId").toString());
        String reason = body.getOrDefault("reason", "").toString();
        return ResponseEntity.ok(service.reject(id, approverId, reason));
    }

    @PutMapping("/applications/{id}/cancel")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<LeaveApplication> cancel(@PathVariable UUID id) {
        return ResponseEntity.ok(service.cancel(id));
    }

    // ---------------------- Holidays ----------------------
    @GetMapping("/holidays/calendars")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<HolidayCalendar>> listCalendars(@RequestParam(required = false) UUID companyId) {
        return ResponseEntity.ok(companyId == null
                ? holidayService.findAllCalendars()
                : holidayService.findCalendarsForCompany(companyId));
    }

    @PostMapping("/holidays/calendars")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_ADMIN')")
    public ResponseEntity<HolidayCalendar> createCalendar(@RequestBody HolidayCalendar calendar) {
        return ResponseEntity.status(HttpStatus.CREATED).body(holidayService.createCalendar(calendar));
    }

    @PutMapping("/holidays/calendars/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_ADMIN')")
    public ResponseEntity<HolidayCalendar> updateCalendar(@PathVariable UUID id, @RequestBody HolidayCalendar calendar) {
        return ResponseEntity.ok(holidayService.updateCalendar(id, calendar));
    }

    @DeleteMapping("/holidays/calendars/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_ADMIN')")
    public ResponseEntity<Void> deleteCalendar(@PathVariable UUID id) {
        holidayService.deleteCalendar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/holidays")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<Holiday>> listHolidays(@RequestParam(required = false) UUID calendarId,
                                                     @RequestParam(required = false) Integer year) {
        if (calendarId != null) {
            return ResponseEntity.ok(holidayService.listHolidays(calendarId));
        }
        return ResponseEntity.ok(holidayService.listHolidaysForYear(year));
    }

    @GetMapping("/holidays/range")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<Holiday>> holidaysInRange(@RequestParam UUID calendarId,
                                                         @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                                                         @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ResponseEntity.ok(holidayService.findHolidaysInRange(calendarId, from, to));
    }

    @PostMapping("/holidays")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_ADMIN')")
    public ResponseEntity<Holiday> createHoliday(@RequestBody Holiday h) {
        return ResponseEntity.status(HttpStatus.CREATED).body(holidayService.addHoliday(h));
    }

    @PutMapping("/holidays/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_ADMIN')")
    public ResponseEntity<Holiday> updateHoliday(@PathVariable UUID id, @RequestBody Holiday h) {
        return ResponseEntity.ok(holidayService.updateHoliday(id, h));
    }

    @DeleteMapping("/holidays/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_ADMIN')")
    public ResponseEntity<Void> deleteHoliday(@PathVariable UUID id) {
        holidayService.deleteHoliday(id);
        return ResponseEntity.noContent().build();
    }

    // ---------------------- Policies ----------------------
    @GetMapping("/policies")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE','HR_ADMIN')")
    public ResponseEntity<List<LeavePolicy>> listPolicies(@RequestParam(required = false) UUID companyId,
                                                          @RequestParam(required = false) UUID leaveTypeId) {
        if (leaveTypeId != null) return ResponseEntity.ok(policyService.findByLeaveType(leaveTypeId));
        if (companyId != null) return ResponseEntity.ok(policyService.findByCompany(companyId));
        return ResponseEntity.ok(policyService.findAll());
    }

    @GetMapping("/policies/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<LeavePolicy> getPolicy(@PathVariable UUID id) {
        return ResponseEntity.ok(policyService.findById(id));
    }

    @PostMapping("/policies")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_ADMIN')")
    public ResponseEntity<LeavePolicy> createPolicy(@RequestBody LeavePolicy policy) {
        return ResponseEntity.status(HttpStatus.CREATED).body(policyService.create(policy));
    }

    @PutMapping("/policies/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_ADMIN')")
    public ResponseEntity<LeavePolicy> updatePolicy(@PathVariable UUID id, @RequestBody LeavePolicy policy) {
        return ResponseEntity.ok(policyService.update(id, policy));
    }

    @DeleteMapping("/policies/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_ADMIN')")
    public ResponseEntity<Void> deletePolicy(@PathVariable UUID id) {
        policyService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/policies/{id}/assign")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_ADMIN')")
    public ResponseEntity<LeavePolicyAssignment> assign(@PathVariable UUID id,
                                                       @RequestBody LeavePolicyAssignment assignment) {
        assignment.setPolicyId(id);
        return ResponseEntity.status(HttpStatus.CREATED).body(policyService.assign(assignment));
    }

    @GetMapping("/policies/{id}/assignments")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_ADMIN')")
    public ResponseEntity<List<LeavePolicyAssignment>> listAssignments(@PathVariable UUID id) {
        return ResponseEntity.ok(policyService.listAssignments(id));
    }

    @GetMapping("/policy-assignments/employee/{employeeId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<LeavePolicyAssignment>> assignmentsForEmployee(@PathVariable UUID employeeId) {
        return ResponseEntity.ok(policyService.findAssignmentsForEmployee(employeeId));
    }

    @PostMapping("/evaluate")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<LeavePolicyEvaluationResult> evaluate(@RequestBody Map<String, Object> body) {
        UUID employeeId = UUID.fromString(body.get("employeeId").toString());
        UUID leaveTypeId = UUID.fromString(body.get("leaveTypeId").toString());
        LocalDate from = LocalDate.parse(body.get("fromDate").toString());
        LocalDate to = LocalDate.parse(body.get("toDate").toString());
        LeaveType type = service.findLeaveTypeById(leaveTypeId);
        UUID calendarId = holidayService.findOrCreateDefault(type.getCompanyId()).getId();
        LeavePolicy policy = policyService.resolvePolicy(employeeId, null, type.getCompanyId(), leaveTypeId);
        return ResponseEntity.ok(policyService.evaluate(policy, calendarId, from, to));
    }

    // ---------------------- Accrual ----------------------
    @PostMapping("/accrual/run")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_ADMIN')")
    public ResponseEntity<LeaveBalance> runAccrual(@RequestParam UUID employeeId,
                                                  @RequestParam UUID leaveTypeId,
                                                  @RequestParam(required = false) UUID departmentId,
                                                  @RequestParam(required = false) UUID companyId,
                                                  @RequestParam(required = false) Integer year,
                                                  @RequestParam(required = false) Integer month) {
        int y = year != null ? year : LocalDate.now().getYear();
        int m = month != null ? month : LocalDate.now().getMonthValue();
        return ResponseEntity.ok(service.triggerAccrual(employeeId, leaveTypeId, departmentId, companyId, y, m));
    }

    @GetMapping("/accrual/{employeeId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<LeaveAccrualLedger>> accrualFor(@PathVariable UUID employeeId) {
        return ResponseEntity.ok(accrualService.findByEmployee(employeeId));
    }

    // ---------------------- Reports stub ----------------------
    @GetMapping("/reports/summary")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE','HR_ADMIN')")
    public ResponseEntity<Map<String, Object>> reportSummary(@RequestParam(required = false) Integer year) {
        int y = year != null ? year : LocalDate.now().getYear();
        var apps = applicationRepo.findAll();
        long total = apps.size();
        long pending = apps.stream().filter(a -> "PENDING".equals(a.getStatus())).count();
        long approved = apps.stream().filter(a -> "APPROVED".equals(a.getStatus())).count();
        long rejected = apps.stream().filter(a -> "REJECTED".equals(a.getStatus())).count();
        long cancelled = apps.stream().filter(a -> "CANCELLED".equals(a.getStatus())).count();
        return ResponseEntity.ok(Map.of(
                "year", y,
                "total", total,
                "pending", pending,
                "approved", approved,
                "rejected", rejected,
                "cancelled", cancelled
        ));
    }
}
