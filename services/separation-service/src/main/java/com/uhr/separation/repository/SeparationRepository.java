package com.uhr.separation.repository;
import com.uhr.separation.entity.Separation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;
public interface SeparationRepository extends JpaRepository<Separation, UUID> {
    List<Separation> findByEmployeeIdOrderByCreatedAtDesc(UUID employeeId);
    List<Separation> findByCompanyIdOrderByCreatedAtDesc(UUID companyId);
    List<Separation> findByStatus(String status);
    List<Separation> findByType(String type);
    List<Separation> findByCompanyIdAndStatus(UUID companyId, String status);
}
