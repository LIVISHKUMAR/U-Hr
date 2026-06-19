package com.uhr.employee.repository;

import com.uhr.employee.entity.JobTitle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface JobTitleRepository
        extends JpaRepository<JobTitle, UUID> {
    List<JobTitle> findAllByCompanyId(UUID companyId);
    List<JobTitle> findAllByCompanyIdAndIsActiveTrue(UUID companyId);
    List<JobTitle> findAllByJobFamily(String jobFamily);
    Optional<JobTitle> findByCompanyIdAndCode(UUID companyId, String code);
}
