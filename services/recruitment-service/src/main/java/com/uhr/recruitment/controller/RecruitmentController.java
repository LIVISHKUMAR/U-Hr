package com.uhr.recruitment.controller;

import com.uhr.recruitment.entity.Candidate;
import com.uhr.recruitment.entity.Interview;
import com.uhr.recruitment.entity.JobRequisition;
import com.uhr.recruitment.service.RecruitmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/recruitment")
@RequiredArgsConstructor
public class RecruitmentController {

    private final RecruitmentService recruitmentService;

    @PostMapping("/requisitions")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','DEPARTMENT_MANAGER')")
    public ResponseEntity<JobRequisition> createRequisition(@RequestBody JobRequisition requisition) {
        return ResponseEntity.status(HttpStatus.CREATED).body(recruitmentService.createRequisition(requisition));
    }

    @PutMapping("/requisitions/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','DEPARTMENT_MANAGER')")
    public ResponseEntity<JobRequisition> updateRequisition(@PathVariable UUID id, @RequestBody JobRequisition requisition) {
        return ResponseEntity.ok(recruitmentService.updateRequisition(id, requisition));
    }

    @DeleteMapping("/requisitions/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<Void> deleteRequisition(@PathVariable UUID id) {
        recruitmentService.deleteRequisition(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/requisitions/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE','DEPARTMENT_MANAGER')")
    public ResponseEntity<JobRequisition> getRequisition(@PathVariable UUID id) {
        return ResponseEntity.ok(recruitmentService.getRequisition(id));
    }

    @GetMapping("/requisitions")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE','DEPARTMENT_MANAGER')")
    public ResponseEntity<List<JobRequisition>> getAllRequisitions() {
        return ResponseEntity.ok(recruitmentService.getAllRequisitions());
    }

    @PostMapping("/candidates")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<Candidate> createCandidate(@RequestBody Candidate candidate) {
        return ResponseEntity.status(HttpStatus.CREATED).body(recruitmentService.createCandidate(candidate));
    }

    @PutMapping("/candidates/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<Candidate> updateCandidate(@PathVariable UUID id, @RequestBody Candidate candidate) {
        return ResponseEntity.ok(recruitmentService.updateCandidate(id, candidate));
    }

    @DeleteMapping("/candidates/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<Void> deleteCandidate(@PathVariable UUID id) {
        recruitmentService.deleteCandidate(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/candidates/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<Candidate> getCandidate(@PathVariable UUID id) {
        return ResponseEntity.ok(recruitmentService.getCandidate(id));
    }

    @GetMapping("/candidates")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<List<Candidate>> getAllCandidates() {
        return ResponseEntity.ok(recruitmentService.getAllCandidates());
    }

    @PostMapping("/interviews")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<Interview> createInterview(@RequestBody Interview interview) {
        return ResponseEntity.status(HttpStatus.CREATED).body(recruitmentService.createInterview(interview));
    }

    @PutMapping("/interviews/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<Interview> updateInterview(@PathVariable UUID id, @RequestBody Interview interview) {
        return ResponseEntity.ok(recruitmentService.updateInterview(id, interview));
    }

    @DeleteMapping("/interviews/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<Void> deleteInterview(@PathVariable UUID id) {
        recruitmentService.deleteInterview(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/interviews/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<Interview> getInterview(@PathVariable UUID id) {
        return ResponseEntity.ok(recruitmentService.getInterview(id));
    }

    @GetMapping("/interviews")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<List<Interview>> getAllInterviews() {
        return ResponseEntity.ok(recruitmentService.getAllInterviews());
    }
}