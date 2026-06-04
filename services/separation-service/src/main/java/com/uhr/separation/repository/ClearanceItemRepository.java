package com.uhr.separation.repository;
import com.uhr.separation.entity.ClearanceItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;
public interface ClearanceItemRepository extends JpaRepository<ClearanceItem, UUID> {
    List<ClearanceItem> findBySeparationId(UUID separationId);
    List<ClearanceItem> findBySeparationIdAndDepartment(UUID separationId, String department);
    List<ClearanceItem> findBySeparationIdAndIsCompleted(UUID separationId, boolean isCompleted);
}
