package com.uhr.performance.repository;

import com.uhr.performance.entity.Appraisal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface AppraisalRepository extends JpaRepository<Appraisal, UUID> {
}