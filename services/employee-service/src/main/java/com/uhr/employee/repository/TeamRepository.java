package com.uhr.employee.repository;

import com.uhr.employee.entity.Team;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface TeamRepository
        extends JpaRepository<Team, UUID> {
    List<Team> findAllByDepartmentId(UUID departmentId);
    List<Team> findAllByCompanyId(UUID companyId);
    List<Team> findAllByDepartmentIdAndIsActiveTrue(UUID departmentId);
}
