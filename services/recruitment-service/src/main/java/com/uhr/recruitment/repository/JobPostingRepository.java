package com.uhr.recruitment.repository;

import com.uhr.recruitment.entity.JobPosting;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface JobPostingRepository extends JpaRepository<JobPosting, UUID> {
    List<JobPosting> findByStatus(String status);
    List<JobPosting> findByCompanyId(UUID companyId);
    List<JobPosting> findByRequisitionId(UUID requisitionId);
}
