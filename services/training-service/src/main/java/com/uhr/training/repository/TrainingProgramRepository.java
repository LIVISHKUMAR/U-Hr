package com.uhr.training.repository;

import com.uhr.training.entity.TrainingProgram;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface TrainingProgramRepository extends JpaRepository<TrainingProgram, UUID> {
    List<TrainingProgram> findByCompanyId(UUID companyId);
    List<TrainingProgram> findByStatus(TrainingProgram.ProgramStatus status);
    List<TrainingProgram> findByCategory(String category);
}
