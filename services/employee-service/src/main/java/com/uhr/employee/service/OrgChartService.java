package com.uhr.employee.service;

import com.uhr.employee.entity.Employee;
import com.uhr.employee.entity.ReportingLine;
import com.uhr.employee.repository.EmployeeRepository;
import com.uhr.employee.repository.ReportingLineRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;

/**
 * Phase 1.3 follow-up: builds the org chart as a tree of employees
 * rooted at the CEO / top-most node(s). Uses ReportingLine.PRIMARY rows
 * to traverse up (manager of employee) and down (reports of manager).
 */
@Service
@RequiredArgsConstructor
public class OrgChartService {

    private final EmployeeRepository employeeRepo;
    private final ReportingLineRepository reportingLineRepo;

    public record OrgNode(
            UUID id,
            String employeeCode,
            String name,
            String title,
            String department,
            String location,
            String photographUrl,
            List<OrgNode> reports
    ) {}

    @Transactional(readOnly = true)
    public List<OrgNode> buildChart() {
        List<Employee> all = employeeRepo.findAll();
        Map<UUID, Employee> byId = new HashMap<>();
        for (Employee e : all) byId.put(e.getId(), e);

        // Build parent map from active primary reporting lines
        Map<UUID, UUID> parentOf = new HashMap<>();
        Map<UUID, List<UUID>> childrenOf = new HashMap<>();
        for (Employee e : all) {
            Optional<ReportingLine> line = reportingLineRepo.findActivePrimary(e.getId(), LocalDate.now());
            line.ifPresent(r -> {
                if (r.getManagerId() != null) {
                    parentOf.put(e.getId(), r.getManagerId());
                    childrenOf.computeIfAbsent(r.getManagerId(), k -> new ArrayList<>()).add(e.getId());
                }
            });
        }

        // Roots = employees with no manager in our set
        Set<UUID> roots = new HashSet<>(byId.keySet());
        roots.removeAll(parentOf.keySet());

        List<OrgNode> tree = new ArrayList<>();
        for (UUID rootId : roots) {
            tree.add(buildNode(rootId, byId, childrenOf, new HashSet<>()));
        }
        return tree;
    }

    @Transactional(readOnly = true)
    public OrgNode subtreeFor(UUID managerId, int maxDepth) {
        List<Employee> all = employeeRepo.findAll();
        Map<UUID, Employee> byId = new HashMap<>();
        for (Employee e : all) byId.put(e.getId(), e);

        Map<UUID, List<UUID>> childrenOf = new HashMap<>();
        for (Employee e : all) {
            reportingLineRepo.findActivePrimary(e.getId(), LocalDate.now())
                    .ifPresent(r -> {
                        if (r.getManagerId() != null) {
                            childrenOf.computeIfAbsent(r.getManagerId(), k -> new ArrayList<>()).add(e.getId());
                        }
                    });
        }
        return buildNodeBounded(managerId, byId, childrenOf, new HashSet<>(), maxDepth, 0);
    }

    private OrgNode buildNode(UUID id,
                              Map<UUID, Employee> byId,
                              Map<UUID, List<UUID>> childrenOf,
                              Set<UUID> seen) {
        if (seen.contains(id)) return null;
        seen.add(id);
        Employee e = byId.get(id);
        if (e == null) return null;
        List<OrgNode> kids = new ArrayList<>();
        for (UUID c : childrenOf.getOrDefault(id, List.of())) {
            OrgNode n = buildNode(c, byId, childrenOf, seen);
            if (n != null) kids.add(n);
        }
        return new OrgNode(
                e.getId(),
                e.getEmployeeId(),
                displayName(e),
                e.getEmploymentType(),
                e.getDepartmentId() == null ? null : e.getDepartmentId().toString(),
                e.getLocationId() == null ? null : e.getLocationId().toString(),
                e.getPhotographUrl(),
                kids
        );
    }

    private OrgNode buildNodeBounded(UUID id,
                                     Map<UUID, Employee> byId,
                                     Map<UUID, List<UUID>> childrenOf,
                                     Set<UUID> seen,
                                     int maxDepth,
                                     int depth) {
        if (seen.contains(id) || depth > maxDepth) return null;
        seen.add(id);
        Employee e = byId.get(id);
        if (e == null) return null;
        List<OrgNode> kids = new ArrayList<>();
        for (UUID c : childrenOf.getOrDefault(id, List.of())) {
            OrgNode n = buildNodeBounded(c, byId, childrenOf, seen, maxDepth, depth + 1);
            if (n != null) kids.add(n);
        }
        return new OrgNode(
                e.getId(), e.getEmployeeId(), displayName(e), e.getEmploymentType(),
                e.getDepartmentId() == null ? null : e.getDepartmentId().toString(),
                e.getLocationId() == null ? null : e.getLocationId().toString(),
                e.getPhotographUrl(), kids
        );
    }

    private String displayName(Employee e) {
        return (e.getFirstName() == null ? "" : e.getFirstName())
                + " " + (e.getLastName() == null ? "" : e.getLastName());
    }
}
