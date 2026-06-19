package com.uhr.training.service;

import com.uhr.training.entity.TrainingNomination;
import com.uhr.training.entity.TrainingNomination.NominationStatus;
import com.uhr.training.repository.TrainingNominationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TrainingNominationService {

    private final TrainingNominationRepository nominationRepo;

    @Value("${feature.training.nominations:true}")
    private boolean enabled;

    public boolean isEnabled() { return enabled; }

    public List<TrainingNomination> listByEmployee(UUID employeeId) {
        return nominationRepo.findByEmployeeIdOrderByCreatedAtDesc(employeeId);
    }

    public List<TrainingNomination> listByProgram(UUID programId) {
        return nominationRepo.findByProgramIdOrderByCreatedAtDesc(programId);
    }

    public List<TrainingNomination> listPendingForManager(UUID managerId) {
        return nominationRepo.findByManagerIdAndStatusOrderByCreatedAtDesc(managerId, NominationStatus.NOMINATED);
    }

    public TrainingNomination getById(UUID id) {
        return nominationRepo.findById(id).orElseThrow(() -> new RuntimeException("Training nomination not found"));
    }

    @Transactional
    public TrainingNomination create(TrainingNomination nomination) {
        if (!enabled) throw new RuntimeException("Training nominations feature is disabled");
        nomination.setStatus(NominationStatus.NOMINATED);
        return nominationRepo.save(nomination);
    }

    @Transactional
    public TrainingNomination managerApprove(UUID id, UUID managerId, String comments) {
        TrainingNomination nom = getById(id);
        if (NominationStatus.NOMINATED != nom.getStatus()) throw new RuntimeException("Nomination is not in NOMINATED status");
        nom.setManagerId(managerId);
        nom.setManagerComments(comments);
        nom.setManagerApprovedAt(LocalDateTime.now());
        nom.setStatus(NominationStatus.MANAGER_APPROVED);
        return nominationRepo.save(nom);
    }

    @Transactional
    public TrainingNomination lndApprove(UUID id, UUID lndId, String comments) {
        TrainingNomination nom = getById(id);
        if (NominationStatus.MANAGER_APPROVED != nom.getStatus()) throw new RuntimeException("Nomination not manager-approved");
        nom.setLndId(lndId);
        nom.setLndComments(comments);
        nom.setLndApprovedAt(LocalDateTime.now());
        nom.setStatus(NominationStatus.LND_APPROVED);
        return nominationRepo.save(nom);
    }

    @Transactional
    public TrainingNomination enroll(UUID id) {
        TrainingNomination nom = getById(id);
        if (NominationStatus.LND_APPROVED != nom.getStatus()) throw new RuntimeException("Nomination not L&D approved");
        nom.setEnrollmentDate(LocalDateTime.now());
        nom.setStatus(NominationStatus.ENROLLED);
        return nominationRepo.save(nom);
    }

    @Transactional
    public TrainingNomination complete(UUID id, java.math.BigDecimal score, String certUrl) {
        TrainingNomination nom = getById(id);
        if (NominationStatus.ENROLLED != nom.getStatus()) throw new RuntimeException("Nomination not enrolled");
        nom.setCompletionDate(LocalDateTime.now());
        nom.setScore(score);
        nom.setCertificateUrl(certUrl);
        nom.setStatus(NominationStatus.COMPLETED);
        return nominationRepo.save(nom);
    }

    @Transactional
    public TrainingNomination reject(UUID id, String comments) {
        TrainingNomination nom = getById(id);
        if (NominationStatus.COMPLETED == nom.getStatus()) throw new RuntimeException("Cannot reject completed nomination");
        nom.setManagerComments(comments);
        nom.setStatus(NominationStatus.REJECTED);
        return nominationRepo.save(nom);
    }

    @Transactional
    public TrainingNomination cancel(UUID id) {
        TrainingNomination nom = getById(id);
        if (NominationStatus.COMPLETED == nom.getStatus()) throw new RuntimeException("Cannot cancel completed nomination");
        nom.setStatus(NominationStatus.CANCELLED);
        return nominationRepo.save(nom);
    }

    @Transactional
    public void delete(UUID id) {
        nominationRepo.deleteById(id);
    }
}
