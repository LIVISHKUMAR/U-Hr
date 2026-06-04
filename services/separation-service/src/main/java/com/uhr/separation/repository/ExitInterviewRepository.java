package com.uhr.separation.repository;
import com.uhr.separation.entity.ExitInterview;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;
public interface ExitInterviewRepository extends JpaRepository<ExitInterview, UUID> {
    List<ExitInterview> findBySeparationId(UUID separationId);
    List<ExitInterview> findByConductedBy(UUID conductedBy);
}
