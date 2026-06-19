package com.uhr.recruitment.service;

import com.uhr.recruitment.entity.*;
import com.uhr.recruitment.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class RecruitmentService {

    private final JobRequisitionRepository requisitionRepository;
    private final CandidateRepository candidateRepository;
    private final InterviewRepository interviewRepository;
    private final JobPostingRepository postingRepo;
    private final CandidatePipelineRepository pipelineRepo;
    private final OfferLetterRepository offerRepo;

    // ────── Requisitions ──────
    public JobRequisition createRequisition(JobRequisition r) { return requisitionRepository.save(r); }
    public JobRequisition updateRequisition(UUID id, JobRequisition r) {
        JobRequisition e = requisitionRepository.findById(id).orElseThrow();
        e.setPositionTitle(r.getPositionTitle());
        e.setDepartmentId(r.getDepartmentId());
        e.setVacancies(r.getVacancies());
        e.setJobGrade(r.getJobGrade());
        e.setSkillsRequired(r.getSkillsRequired());
        e.setBudget(r.getBudget());
        e.setExpectedJoiningDate(r.getExpectedJoiningDate());
        e.setJustification(r.getJustification());
        e.setStatus(r.getStatus());
        e.setApprovedBy(r.getApprovedBy());
        e.setCompanyId(r.getCompanyId());
        return requisitionRepository.save(e);
    }
    public void deleteRequisition(UUID id) { requisitionRepository.deleteById(id); }
    public JobRequisition getRequisition(UUID id) { return requisitionRepository.findById(id).orElseThrow(); }
    public List<JobRequisition> getAllRequisitions() { return requisitionRepository.findAll(); }
    public List<JobRequisition> getRequisitionsByStatus(String status) {
        return requisitionRepository.findAll().stream()
            .filter(r -> status == null || status.equals(r.getStatus().name()))
            .toList();
    }

    // ────── Candidates ──────
    public Candidate createCandidate(Candidate c) { return candidateRepository.save(c); }
    public Candidate updateCandidate(UUID id, Candidate c) {
        Candidate e = candidateRepository.findById(id).orElseThrow();
        e.setFirstName(c.getFirstName());
        e.setLastName(c.getLastName());
        e.setEmail(c.getEmail());
        e.setPhone(c.getPhone());
        e.setResumeUrl(c.getResumeUrl());
        e.setSource(c.getSource());
        e.setStatus(c.getStatus());
        e.setCurrentCtc(c.getCurrentCtc());
        e.setExpectedCtc(c.getExpectedCtc());
        e.setInterviewScore(c.getInterviewScore());
        e.setFeedback(c.getFeedback());
        e.setAppliedDate(c.getAppliedDate());
        e.setRequisitionId(c.getRequisitionId());
        return candidateRepository.save(e);
    }
    public void deleteCandidate(UUID id) { candidateRepository.deleteById(id); }
    public Candidate getCandidate(UUID id) { return candidateRepository.findById(id).orElseThrow(); }
    public List<Candidate> getAllCandidates() { return candidateRepository.findAll(); }
    public List<Candidate> getCandidatesByRequisition(UUID requisitionId) {
        return candidateRepository.findAll().stream()
            .filter(c -> requisitionId.equals(c.getRequisitionId()))
            .toList();
    }

    // ────── Interviews ──────
    public Interview createInterview(Interview i) { return interviewRepository.save(i); }
    public Interview updateInterview(UUID id, Interview i) {
        Interview e = interviewRepository.findById(id).orElseThrow();
        e.setCandidateId(i.getCandidateId());
        e.setRoundNumber(i.getRoundNumber());
        e.setRoundName(i.getRoundName());
        e.setInterviewerId(i.getInterviewerId());
        e.setScheduledDate(i.getScheduledDate());
        e.setDurationMinutes(i.getDurationMinutes());
        e.setFeedback(i.getFeedback());
        e.setRating(i.getRating());
        e.setStatus(i.getStatus());
        return interviewRepository.save(e);
    }
    public void deleteInterview(UUID id) { interviewRepository.deleteById(id); }
    public Interview getInterview(UUID id) { return interviewRepository.findById(id).orElseThrow(); }
    public List<Interview> getAllInterviews() { return interviewRepository.findAll(); }
    public List<Interview> getInterviewsByCandidate(UUID candidateId) {
        return interviewRepository.findAll().stream()
            .filter(i -> candidateId.equals(i.getCandidateId()))
            .toList();
    }

    // ────── Job Postings ──────
    public List<JobPosting> listPostings(String status) {
        if (status != null) return postingRepo.findByStatus(status);
        return postingRepo.findAll();
    }
    public JobPosting getPosting(UUID id) { return postingRepo.findById(id).orElseThrow(); }
    public JobPosting createPosting(JobPosting p) { return postingRepo.save(p); }
    public JobPosting updatePosting(UUID id, JobPosting p) {
        JobPosting e = postingRepo.findById(id).orElseThrow();
        e.setTitle(p.getTitle());
        e.setDescription(p.getDescription());
        e.setLocation(p.getLocation());
        e.setEmploymentType(p.getEmploymentType());
        e.setSalaryMin(p.getSalaryMin());
        e.setSalaryMax(p.getSalaryMax());
        e.setCurrency(p.getCurrency());
        e.setIsRemote(p.getIsRemote());
        e.setApplicationDeadline(p.getApplicationDeadline());
        if (p.getStatus() != null) e.setStatus(p.getStatus());
        return postingRepo.save(e);
    }
    @Transactional
    public JobPosting publishPosting(UUID id) {
        JobPosting p = postingRepo.findById(id).orElseThrow();
        p.setStatus("PUBLISHED");
        p.setPublishedAt(LocalDateTime.now());
        return postingRepo.save(p);
    }
    @Transactional
    public JobPosting closePosting(UUID id) {
        JobPosting p = postingRepo.findById(id).orElseThrow();
        p.setStatus("CLOSED");
        p.setClosedAt(LocalDateTime.now());
        return postingRepo.save(p);
    }

    // ────── Pipeline ──────
    private static final List<String> PIPELINE_STAGES =
        List.of("APPLIED", "SCREENING", "SHORTLISTED", "INTERVIEW", "OFFER", "HIRED");

    public List<CandidatePipeline> getPipelineForCandidate(UUID candidateId) {
        return pipelineRepo.findByCandidateIdOrderByEnteredAtDesc(candidateId);
    }
    public List<CandidatePipeline> getPipelineForRequisition(UUID requisitionId) {
        return pipelineRepo.findByRequisitionIdOrderByStageOrderAscEnteredAtDesc(requisitionId);
    }
    public List<CandidatePipeline> getCandidatesInStage(UUID requisitionId, String stage) {
        return pipelineRepo.findByReqAndStage(requisitionId, stage);
    }

    @Transactional
    public CandidatePipeline enterStage(UUID candidateId, UUID requisitionId, String stage, UUID decidedBy) {
        // Close any current open stage
        List<CandidatePipeline> open = pipelineRepo.findCurrentStage(candidateId);
        for (CandidatePipeline cp : open) {
            cp.setExitedAt(LocalDateTime.now());
            long hours = java.time.Duration.between(cp.getEnteredAt(), cp.getExitedAt()).toHours();
            cp.setDurationHours(BigDecimal.valueOf(hours));
            pipelineRepo.save(cp);
        }
        int order = PIPELINE_STAGES.indexOf(stage);
        if (order < 0) order = 0;
        CandidatePipeline cp = CandidatePipeline.builder()
            .candidateId(candidateId)
            .requisitionId(requisitionId)
            .stage(stage)
            .stageOrder(order)
            .enteredAt(LocalDateTime.now())
            .decision("PROCEED")
            .decidedBy(decidedBy)
            .build();
        // Also update candidate status
        Candidate c = candidateRepository.findById(candidateId).orElse(null);
        if (c != null) {
            try { c.setStatus(Candidate.CandidateStatus.valueOf(stage)); } catch (IllegalArgumentException ignore) {}
            candidateRepository.save(c);
        }
        return pipelineRepo.save(cp);
    }

    @Transactional
    public CandidatePipeline rejectInStage(UUID candidateId, UUID requisitionId, String stage, UUID decidedBy, String feedback) {
        List<CandidatePipeline> open = pipelineRepo.findCurrentStage(candidateId);
        for (CandidatePipeline cp : open) {
            cp.setExitedAt(LocalDateTime.now());
            cp.setDecision("REJECT");
            cp.setFeedback(feedback);
            cp.setDecidedBy(decidedBy);
            long hours = java.time.Duration.between(cp.getEnteredAt(), cp.getExitedAt()).toHours();
            cp.setDurationHours(BigDecimal.valueOf(hours));
            pipelineRepo.save(cp);
        }
        Candidate c = candidateRepository.findById(candidateId).orElse(null);
        if (c != null) {
            c.setStatus(Candidate.CandidateStatus.REJECTED);
            candidateRepository.save(c);
        }
        CandidatePipeline cp = CandidatePipeline.builder()
            .candidateId(candidateId).requisitionId(requisitionId)
            .stage(stage).stageOrder(PIPELINE_STAGES.indexOf(stage))
            .enteredAt(LocalDateTime.now()).decision("REJECT")
            .decidedBy(decidedBy).feedback(feedback).build();
        return pipelineRepo.save(cp);
    }

    // ────── Offer Letters ──────
    public List<OfferLetter> listOffers(String status) {
        if (status != null) return offerRepo.findByStatus(status);
        return offerRepo.findAll();
    }
    public OfferLetter getOffer(UUID id) { return offerRepo.findById(id).orElseThrow(); }
    @Transactional
    public OfferLetter createOffer(OfferLetter o) { return offerRepo.save(o); }
    @Transactional
    public OfferLetter sendOffer(UUID id) {
        OfferLetter o = offerRepo.findById(id).orElseThrow();
        o.setStatus("SENT");
        o.setSentAt(LocalDateTime.now());
        return offerRepo.save(o);
    }
    @Transactional
    public OfferLetter acceptOffer(UUID id) {
        OfferLetter o = offerRepo.findById(id).orElseThrow();
        o.setStatus("ACCEPTED");
        o.setRespondedAt(LocalDateTime.now());
        offerRepo.save(o);
        // Move candidate to HIRED
        enterStage(o.getCandidateId(), o.getRequisitionId(), "HIRED", null);
        return o;
    }
    @Transactional
    public OfferLetter rejectOffer(UUID id) {
        OfferLetter o = offerRepo.findById(id).orElseThrow();
        o.setStatus("REJECTED");
        o.setRespondedAt(LocalDateTime.now());
        return offerRepo.save(o);
    }

    // ────── Pipeline stats ──────
    public Map<String, Object> getPipelineStats(UUID requisitionId) {
        Map<String, Object> stats = new LinkedHashMap<>();
        for (String stage : PIPELINE_STAGES) {
            List<CandidatePipeline> inStage = pipelineRepo.findByReqAndStage(requisitionId, stage);
            stats.put(stage, inStage.size());
        }
        return stats;
    }
}