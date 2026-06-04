package com.uhr.recruitment.service;

import com.uhr.recruitment.entity.Candidate;
import com.uhr.recruitment.entity.Interview;
import com.uhr.recruitment.entity.JobRequisition;
import com.uhr.recruitment.repository.CandidateRepository;
import com.uhr.recruitment.repository.InterviewRepository;
import com.uhr.recruitment.repository.JobRequisitionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RecruitmentService {

    private final JobRequisitionRepository requisitionRepository;
    private final CandidateRepository candidateRepository;
    private final InterviewRepository interviewRepository;

    public JobRequisition createRequisition(JobRequisition requisition) {
        return requisitionRepository.save(requisition);
    }

    public JobRequisition updateRequisition(UUID id, JobRequisition requisition) {
        JobRequisition existing = requisitionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("JobRequisition not found with id: " + id));
        existing.setPositionTitle(requisition.getPositionTitle());
        existing.setDepartmentId(requisition.getDepartmentId());
        existing.setVacancies(requisition.getVacancies());
        existing.setJobGrade(requisition.getJobGrade());
        existing.setSkillsRequired(requisition.getSkillsRequired());
        existing.setBudget(requisition.getBudget());
        existing.setExpectedJoiningDate(requisition.getExpectedJoiningDate());
        existing.setJustification(requisition.getJustification());
        existing.setStatus(requisition.getStatus());
        existing.setApprovedBy(requisition.getApprovedBy());
        existing.setCompanyId(requisition.getCompanyId());
        return requisitionRepository.save(existing);
    }

    public void deleteRequisition(UUID id) {
        requisitionRepository.deleteById(id);
    }

    public JobRequisition getRequisition(UUID id) {
        return requisitionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("JobRequisition not found with id: " + id));
    }

    public List<JobRequisition> getAllRequisitions() {
        return requisitionRepository.findAll();
    }

    public Candidate createCandidate(Candidate candidate) {
        return candidateRepository.save(candidate);
    }

    public Candidate updateCandidate(UUID id, Candidate candidate) {
        Candidate existing = candidateRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Candidate not found with id: " + id));
        existing.setFirstName(candidate.getFirstName());
        existing.setLastName(candidate.getLastName());
        existing.setEmail(candidate.getEmail());
        existing.setPhone(candidate.getPhone());
        existing.setResumeUrl(candidate.getResumeUrl());
        existing.setSource(candidate.getSource());
        existing.setStatus(candidate.getStatus());
        existing.setCurrentCtc(candidate.getCurrentCtc());
        existing.setExpectedCtc(candidate.getExpectedCtc());
        existing.setInterviewScore(candidate.getInterviewScore());
        existing.setFeedback(candidate.getFeedback());
        existing.setAppliedDate(candidate.getAppliedDate());
        existing.setRequisitionId(candidate.getRequisitionId());
        return candidateRepository.save(existing);
    }

    public void deleteCandidate(UUID id) {
        candidateRepository.deleteById(id);
    }

    public Candidate getCandidate(UUID id) {
        return candidateRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Candidate not found with id: " + id));
    }

    public List<Candidate> getAllCandidates() {
        return candidateRepository.findAll();
    }

    public Interview createInterview(Interview interview) {
        return interviewRepository.save(interview);
    }

    public Interview updateInterview(UUID id, Interview interview) {
        Interview existing = interviewRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Interview not found with id: " + id));
        existing.setCandidateId(interview.getCandidateId());
        existing.setRoundNumber(interview.getRoundNumber());
        existing.setRoundName(interview.getRoundName());
        existing.setInterviewerId(interview.getInterviewerId());
        existing.setScheduledDate(interview.getScheduledDate());
        existing.setDurationMinutes(interview.getDurationMinutes());
        existing.setFeedback(interview.getFeedback());
        existing.setRating(interview.getRating());
        existing.setStatus(interview.getStatus());
        return interviewRepository.save(existing);
    }

    public void deleteInterview(UUID id) {
        interviewRepository.deleteById(id);
    }

    public Interview getInterview(UUID id) {
        return interviewRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Interview not found with id: " + id));
    }

    public List<Interview> getAllInterviews() {
        return interviewRepository.findAll();
    }
}