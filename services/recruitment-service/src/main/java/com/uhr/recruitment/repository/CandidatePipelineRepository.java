package com.uhr.recruitment.repository;

import com.uhr.recruitment.entity.CandidatePipeline;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.UUID;

public interface CandidatePipelineRepository extends JpaRepository<CandidatePipeline, UUID> {
    List<CandidatePipeline> findByCandidateIdOrderByEnteredAtDesc(UUID candidateId);
    List<CandidatePipeline> findByRequisitionIdOrderByStageOrderAscEnteredAtDesc(UUID requisitionId);

    @Query("SELECT cp FROM CandidatePipeline cp WHERE cp.candidateId = :candidateId AND cp.exitedAt IS NULL")
    List<CandidatePipeline> findCurrentStage(@Param("candidateId") UUID candidateId);

    @Query("SELECT cp FROM CandidatePipeline cp WHERE cp.requisitionId = :reqId AND cp.stage = :stage AND cp.exitedAt IS NULL")
    List<CandidatePipeline> findByReqAndStage(@Param("reqId") UUID reqId, @Param("stage") String stage);
}
