package com.uhr.training.repository;

import com.uhr.training.entity.TrainingNomination;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface TrainingNominationRepository extends JpaRepository<TrainingNomination, UUID> {
    List<TrainingNomination> findByEmployeeIdOrderByCreatedAtDesc(UUID employeeId);
    List<TrainingNomination> findByProgramIdOrderByCreatedAtDesc(UUID programId);
    List<TrainingNomination> findByEmployeeId(UUID employeeId);
    List<TrainingNomination> findByProgramId(UUID programId);
    List<TrainingNomination> findByCompanyIdAndStatus(UUID companyId, TrainingNomination.NominationStatus status);
    List<TrainingNomination> findByManagerIdAndStatusOrderByCreatedAtDesc(UUID managerId, TrainingNomination.NominationStatus status);
}
