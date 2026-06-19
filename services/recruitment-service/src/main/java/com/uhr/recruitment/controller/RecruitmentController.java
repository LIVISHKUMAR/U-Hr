package com.uhr.recruitment.controller;

import com.uhr.recruitment.entity.*;
import com.uhr.recruitment.service.RecruitmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/recruitment")
@RequiredArgsConstructor
public class RecruitmentController {

    private final RecruitmentService svc;

    // ────── Requisitions ──────
    @PostMapping("/requisitions")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','DEPARTMENT_MANAGER')")
    public ResponseEntity<JobRequisition> createRequisition(@RequestBody JobRequisition r) {
        return ResponseEntity.status(HttpStatus.CREATED).body(svc.createRequisition(r));
    }
    @PutMapping("/requisitions/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','DEPARTMENT_MANAGER')")
    public ResponseEntity<JobRequisition> updateRequisition(@PathVariable UUID id, @RequestBody JobRequisition r) {
        return ResponseEntity.ok(svc.updateRequisition(id, r));
    }
    @DeleteMapping("/requisitions/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<Void> deleteRequisition(@PathVariable UUID id) { svc.deleteRequisition(id); return ResponseEntity.noContent().build(); }
    @GetMapping("/requisitions/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<JobRequisition> getRequisition(@PathVariable UUID id) { return ResponseEntity.ok(svc.getRequisition(id)); }
    @GetMapping("/requisitions")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<JobRequisition>> getAllRequisitions(@RequestParam(required = false) String status) {
        return ResponseEntity.ok(svc.getRequisitionsByStatus(status));
    }

    // ────── Candidates ──────
    @PostMapping("/candidates")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<Candidate> createCandidate(@RequestBody Candidate c) { return ResponseEntity.status(HttpStatus.CREATED).body(svc.createCandidate(c)); }
    @PutMapping("/candidates/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<Candidate> updateCandidate(@PathVariable UUID id, @RequestBody Candidate c) { return ResponseEntity.ok(svc.updateCandidate(id, c)); }
    @DeleteMapping("/candidates/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<Void> deleteCandidate(@PathVariable UUID id) { svc.deleteCandidate(id); return ResponseEntity.noContent().build(); }
    @GetMapping("/candidates/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Candidate> getCandidate(@PathVariable UUID id) { return ResponseEntity.ok(svc.getCandidate(id)); }
    @GetMapping("/candidates")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<Candidate>> getAllCandidates() { return ResponseEntity.ok(svc.getAllCandidates()); }
    @GetMapping("/candidates/requisition/{reqId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<Candidate>> getCandidatesByRequisition(@PathVariable UUID reqId) { return ResponseEntity.ok(svc.getCandidatesByRequisition(reqId)); }

    // ────── Interviews ──────
    @PostMapping("/interviews")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<Interview> createInterview(@RequestBody Interview i) { return ResponseEntity.status(HttpStatus.CREATED).body(svc.createInterview(i)); }
    @PutMapping("/interviews/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<Interview> updateInterview(@PathVariable UUID id, @RequestBody Interview i) { return ResponseEntity.ok(svc.updateInterview(id, i)); }
    @DeleteMapping("/interviews/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<Void> deleteInterview(@PathVariable UUID id) { svc.deleteInterview(id); return ResponseEntity.noContent().build(); }
    @GetMapping("/interviews/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Interview> getInterview(@PathVariable UUID id) { return ResponseEntity.ok(svc.getInterview(id)); }
    @GetMapping("/interviews")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<Interview>> getAllInterviews() { return ResponseEntity.ok(svc.getAllInterviews()); }
    @GetMapping("/interviews/candidate/{candidateId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<Interview>> getInterviewsByCandidate(@PathVariable UUID candidateId) { return ResponseEntity.ok(svc.getInterviewsByCandidate(candidateId)); }

    // ────── Job Postings ──────
    @GetMapping("/postings")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<JobPosting>> listPostings(@RequestParam(required = false) String status) { return ResponseEntity.ok(svc.listPostings(status)); }
    @GetMapping("/postings/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<JobPosting> getPosting(@PathVariable UUID id) { return ResponseEntity.ok(svc.getPosting(id)); }
    @PostMapping("/postings")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<JobPosting> createPosting(@RequestBody JobPosting p) { return ResponseEntity.status(HttpStatus.CREATED).body(svc.createPosting(p)); }
    @PutMapping("/postings/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<JobPosting> updatePosting(@PathVariable UUID id, @RequestBody JobPosting p) { return ResponseEntity.ok(svc.updatePosting(id, p)); }
    @PostMapping("/postings/{id}/publish")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<JobPosting> publishPosting(@PathVariable UUID id) { return ResponseEntity.ok(svc.publishPosting(id)); }
    @PostMapping("/postings/{id}/close")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<JobPosting> closePosting(@PathVariable UUID id) { return ResponseEntity.ok(svc.closePosting(id)); }

    // ────── Pipeline ──────
    @GetMapping("/pipeline/candidate/{candidateId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<CandidatePipeline>> getPipelineForCandidate(@PathVariable UUID candidateId) { return ResponseEntity.ok(svc.getPipelineForCandidate(candidateId)); }
    @GetMapping("/pipeline/requisition/{reqId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<CandidatePipeline>> getPipelineForRequisition(@PathVariable UUID reqId) { return ResponseEntity.ok(svc.getPipelineForRequisition(reqId)); }
    @GetMapping("/pipeline/requisition/{reqId}/stage/{stage}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<CandidatePipeline>> getCandidatesInStage(@PathVariable UUID reqId, @PathVariable String stage) { return ResponseEntity.ok(svc.getCandidatesInStage(reqId, stage)); }
    @GetMapping("/pipeline/requisition/{reqId}/stats")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Map<String, Object>> getPipelineStats(@PathVariable UUID reqId) { return ResponseEntity.ok(svc.getPipelineStats(reqId)); }
    @PostMapping("/pipeline/candidate/{candidateId}/requisition/{reqId}/enter/{stage}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<CandidatePipeline> enterStage(@PathVariable UUID candidateId, @PathVariable UUID reqId, @PathVariable String stage,
                                                        @RequestHeader(value = "X-User-Id", required = false) String userId) {
        UUID actor = null;
        try { actor = userId != null ? UUID.fromString(userId) : null; } catch (Exception ignore) {}
        return ResponseEntity.ok(svc.enterStage(candidateId, reqId, stage, actor));
    }
    @PostMapping("/pipeline/candidate/{candidateId}/requisition/{reqId}/reject/{stage}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<CandidatePipeline> rejectInStage(@PathVariable UUID candidateId, @PathVariable UUID reqId, @PathVariable String stage,
                                                           @RequestBody(required = false) Map<String, String> body,
                                                           @RequestHeader(value = "X-User-Id", required = false) String userId) {
        UUID actor = null;
        try { actor = userId != null ? UUID.fromString(userId) : null; } catch (Exception ignore) {}
        String feedback = body != null ? body.get("feedback") : null;
        return ResponseEntity.ok(svc.rejectInStage(candidateId, reqId, stage, actor, feedback));
    }

    // ────── Offer Letters ──────
    @GetMapping("/offers")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<OfferLetter>> listOffers(@RequestParam(required = false) String status) { return ResponseEntity.ok(svc.listOffers(status)); }
    @GetMapping("/offers/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<OfferLetter> getOffer(@PathVariable UUID id) { return ResponseEntity.ok(svc.getOffer(id)); }
    @PostMapping("/offers")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<OfferLetter> createOffer(@RequestBody OfferLetter o) { return ResponseEntity.status(HttpStatus.CREATED).body(svc.createOffer(o)); }
    @PostMapping("/offers/{id}/send")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<OfferLetter> sendOffer(@PathVariable UUID id) { return ResponseEntity.ok(svc.sendOffer(id)); }
    @PostMapping("/offers/{id}/accept")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<OfferLetter> acceptOffer(@PathVariable UUID id) { return ResponseEntity.ok(svc.acceptOffer(id)); }
    @PostMapping("/offers/{id}/reject")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<OfferLetter> rejectOffer(@PathVariable UUID id) { return ResponseEntity.ok(svc.rejectOffer(id)); }
}