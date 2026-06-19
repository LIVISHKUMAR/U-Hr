package com.uhr.recruitment.repository;

import com.uhr.recruitment.entity.OfferLetter;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface OfferLetterRepository extends JpaRepository<OfferLetter, UUID> {
    List<OfferLetter> findByCandidateIdOrderByCreatedAtDesc(UUID candidateId);
    List<OfferLetter> findByRequisitionId(UUID requisitionId);
    List<OfferLetter> findByStatus(String status);
}
