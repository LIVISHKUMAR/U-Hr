package com.uhr.leave.repository;
import com.uhr.leave.entity.LeaveType;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
public interface LeaveTypeRepository extends JpaRepository<LeaveType, UUID> {
    List<LeaveType> findByCompanyId(UUID companyId);
    List<LeaveType> findByIsActiveTrue();
    Optional<LeaveType> findByCode(String code);
}
