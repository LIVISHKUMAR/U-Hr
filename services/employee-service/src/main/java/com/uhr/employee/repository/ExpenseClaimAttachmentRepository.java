package com.uhr.employee.repository;

import com.uhr.employee.entity.ExpenseClaimAttachment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface ExpenseClaimAttachmentRepository extends JpaRepository<ExpenseClaimAttachment, UUID> {
    List<ExpenseClaimAttachment> findByClaimId(UUID claimId);
}
