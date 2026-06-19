package com.uhr.employee.service;

import com.uhr.employee.entity.Employee;
import com.uhr.employee.entity.EmployeeContactDetails;
import com.uhr.employee.entity.EmployeePersonalDetails;
import com.uhr.employee.repository.EmployeeContactDetailsRepository;
import com.uhr.employee.repository.EmployeePersonalDetailsRepository;
import com.uhr.employee.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * Phase 1.3 follow-up: detects likely duplicate employees based on
 * personal email, mobile phone, government IDs and full-name fuzzy match.
 *
 * Used by both the create/update flow (blocking) and the admin search
 * endpoint (read-only, scored).
 */
@Service
@RequiredArgsConstructor
public class DuplicateDetectionService {

    private final EmployeeRepository employeeRepo;
    private final EmployeeContactDetailsRepository contactRepo;
    private final EmployeePersonalDetailsRepository personalRepo;

    public record DuplicateMatch(
            String type,
            UUID employeeId,
            String employeeCode,
            String displayName,
            double score,
            String reason
    ) {}

    public record DuplicateReport(
            UUID targetEmployeeId,
            String targetCode,
            List<DuplicateMatch> matches,
            int highestScore
    ) {}

    /**
     * Score a candidate employee against all existing employees.
     * Score is a 0-100 number; >= 70 is considered a probable duplicate.
     */
    @Transactional(readOnly = true)
    public DuplicateReport detect(UUID targetEmployeeId) {
        Employee target = employeeRepo.findById(targetEmployeeId)
                .orElseThrow(() -> new RuntimeException("Employee not found: " + targetEmployeeId));

        EmployeeContactDetails contact = contactRepo.findByEmployeeId(targetEmployeeId).orElse(null);
        EmployeePersonalDetails personal = personalRepo.findByEmployeeId(targetEmployeeId).orElse(null);

        List<Employee> all = employeeRepo.findAll();
        List<DuplicateMatch> matches = new ArrayList<>();
        for (Employee other : all) {
            if (other.getId().equals(targetEmployeeId)) continue;
            DuplicateMatch m = scoreOne(target, contact, personal, other);
            if (m != null) matches.add(m);
        }
        matches.sort(Comparator.comparingDouble(DuplicateMatch::score).reversed());
        int max = matches.isEmpty() ? 0 : (int) Math.round(matches.get(0).score());
        return new DuplicateReport(targetEmployeeId, target.getEmployeeId(), matches, max);
    }

    /**
     * Lightweight check used during create/update to block obvious dupes.
     * Returns the highest-score match (or empty) — caller decides policy.
     */
    @Transactional(readOnly = true)
    public List<DuplicateMatch> quickCheck(String email, String mobile, String govId) {
        List<DuplicateMatch> out = new ArrayList<>();
        if (email != null && !email.isBlank()) {
            List<EmployeeContactDetails> byEmail = contactRepo.findAllByPersonalEmailIgnoreCase(email);
            for (EmployeeContactDetails c : byEmail) {
                if (c.getEmployeeId() == null) continue;
                Employee e = employeeRepo.findById(c.getEmployeeId()).orElse(null);
                if (e == null) continue;
                out.add(new DuplicateMatch("EMAIL", e.getId(), e.getEmployeeId(), displayName(e), 95.0,
                        "Personal email matches"));
            }
        }
        if (mobile != null && !mobile.isBlank()) {
            List<EmployeeContactDetails> byMobile = contactRepo.findAllByMobile(mobile);
            for (EmployeeContactDetails c : byMobile) {
                if (c.getEmployeeId() == null) continue;
                Employee e = employeeRepo.findById(c.getEmployeeId()).orElse(null);
                if (e == null) continue;
                out.add(new DuplicateMatch("MOBILE", e.getId(), e.getEmployeeId(), displayName(e), 90.0,
                        "Mobile matches"));
            }
        }
        if (govId != null && !govId.isBlank()) {
            List<EmployeePersonalDetails> byGov = personalRepo.findByGovernmentId(govId);
            for (EmployeePersonalDetails p : byGov) {
                if (p.getEmployeeId() == null) continue;
                Employee e = employeeRepo.findById(p.getEmployeeId()).orElse(null);
                if (e == null) continue;
                out.add(new DuplicateMatch("GOV_ID", e.getId(), e.getEmployeeId(), displayName(e), 100.0,
                        "Government ID matches"));
            }
        }
        return out;
    }

    private DuplicateMatch scoreOne(Employee target,
                                    EmployeeContactDetails tContact,
                                    EmployeePersonalDetails tPersonal,
                                    Employee other) {
        double score = 0.0;
        StringBuilder reasons = new StringBuilder();

        EmployeeContactDetails oContact = contactRepo.findByEmployeeId(other.getId()).orElse(null);
        if (tContact != null && oContact != null) {
            if (tContact.getPersonalEmail() != null
                    && tContact.getPersonalEmail().equalsIgnoreCase(oContact.getPersonalEmail())) {
                score += 40; reasons.append("email;");
            }
            if (tContact.getMobile() != null
                    && tContact.getMobile().equals(oContact.getMobile())) {
                score += 35; reasons.append("mobile;");
            }
        }

        EmployeePersonalDetails oPersonal = personalRepo.findByEmployeeId(other.getId()).orElse(null);
        if (tPersonal != null && oPersonal != null) {
            if (tPersonal.getGovernmentId() != null
                    && tPersonal.getGovernmentId().equals(oPersonal.getGovernmentId())) {
                score += 50; reasons.append("govId;");
            }
            String tName = (tPersonal.getFirstName() + " " + tPersonal.getLastName()).toLowerCase().trim();
            String oName = (oPersonal.getFirstName() + " " + oPersonal.getLastName()).toLowerCase().trim();
            if (!tName.isBlank() && tName.equals(oName)) {
                score += 20; reasons.append("name;");
            }
            if (tPersonal.getDateOfBirth() != null
                    && tPersonal.getDateOfBirth().equals(oPersonal.getDateOfBirth())) {
                score += 10; reasons.append("dob;");
            }
        }
        if (score < 30) return null;
        return new DuplicateMatch("SCORED", other.getId(), other.getEmployeeId(),
                displayName(other), Math.min(score, 100.0), reasons.toString());
    }

    private String displayName(Employee e) {
        return (e.getFirstName() == null ? "" : e.getFirstName())
                + " " + (e.getLastName() == null ? "" : e.getLastName());
    }
}
