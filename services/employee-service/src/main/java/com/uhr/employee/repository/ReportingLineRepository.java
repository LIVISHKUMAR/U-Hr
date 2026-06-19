package com.uhr.employee.repository;

import com.uhr.employee.entity.ReportingLine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ReportingLineRepository
        extends JpaRepository<ReportingLine, UUID> {

    List<ReportingLine> findAllByEmployeeId(UUID employeeId);

    List<ReportingLine> findAllByManagerId(UUID managerId);

    /**
     * Returns the open (effective_to IS NULL) primary reporting line
     * for an employee. Used by the org chart / hierarchy endpoints.
     */
    @Query("""
            SELECT r FROM ReportingLine r
            WHERE r.employeeId = :employeeId
              AND r.lineType = 'PRIMARY'
              AND r.effectiveFrom <= :today
              AND r.effectiveTo IS NULL
            """)
    Optional<ReportingLine> findActivePrimary(@Param("employeeId") UUID employeeId,
                                              @Param("today") LocalDate today);

    @Query("""
            SELECT r FROM ReportingLine r
            WHERE r.managerId = :managerId
              AND r.effectiveFrom <= :today
              AND (r.effectiveTo IS NULL OR r.effectiveTo >= :today)
            """)
    List<ReportingLine> findActiveForManager(@Param("managerId") UUID managerId,
                                              @Param("today") LocalDate today);
}
