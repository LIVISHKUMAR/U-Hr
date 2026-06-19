package com.uhr.employee.service;

import com.uhr.employee.entity.*;
import com.uhr.employee.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProfileUpdateService {

    private final ProfileUpdateRequestRepository repo;
    private final EmployeeRepository employeeRepo;
    private final EmployeeContactDetailsRepository contactRepo;

    public List<ProfileUpdateRequest> listForEmployee(UUID employeeId) {
        return repo.findByEmployeeIdOrderByCreatedAtDesc(employeeId);
    }
    public List<ProfileUpdateRequest> listForApprover(UUID approverId, String status) {
        if (status != null) return repo.findByApproverIdAndStatus(approverId, status);
        return repo.findByStatus("PENDING");
    }
    public List<ProfileUpdateRequest> listAllPending() { return repo.findByStatus("PENDING"); }

    @Transactional
    public ProfileUpdateRequest submit(ProfileUpdateRequest r) {
        // Capture old value before any change
        if (r.getOldValue() == null) r.setOldValue(captureOldValue(r.getEmployeeId(), r.getFieldPath(), r.getFieldName()));
        r.setStatus("PENDING");
        return repo.save(r);
    }

    @Transactional
    public ProfileUpdateRequest approve(UUID id, UUID approverId, String comments) {
        ProfileUpdateRequest r = repo.findById(id).orElseThrow(() -> new IllegalArgumentException("Request not found"));
        if (!"PENDING".equals(r.getStatus())) throw new IllegalStateException("Request is not pending");
        r.setStatus("APPROVED");
        r.setApproverId(approverId);
        r.setApproverComments(comments);
        r.setApprovedAt(LocalDateTime.now());
        ProfileUpdateRequest saved = repo.save(r);
        applyToEmployee(r);
        return saved;
    }

    @Transactional
    public ProfileUpdateRequest reject(UUID id, UUID approverId, String comments) {
        ProfileUpdateRequest r = repo.findById(id).orElseThrow(() -> new IllegalArgumentException("Request not found"));
        if (!"PENDING".equals(r.getStatus())) throw new IllegalStateException("Request is not pending");
        r.setStatus("REJECTED");
        r.setApproverId(approverId);
        r.setApproverComments(comments);
        r.setApprovedAt(LocalDateTime.now());
        return repo.save(r);
    }

    @Transactional
    public ProfileUpdateRequest cancel(UUID id, UUID employeeId) {
        ProfileUpdateRequest r = repo.findById(id).orElseThrow(() -> new IllegalArgumentException("Request not found"));
        if (!r.getEmployeeId().equals(employeeId)) throw new IllegalArgumentException("Not your request");
        if (!"PENDING".equals(r.getStatus())) throw new IllegalStateException("Request is not pending");
        r.setStatus("CANCELLED");
        return repo.save(r);
    }

    private String captureOldValue(UUID employeeId, String fieldPath, String fieldName) {
        if ("EMPLOYEE".equalsIgnoreCase(fieldPath)) {
            Employee e = employeeRepo.findById(employeeId).orElse(null);
            if (e == null) return null;
            return readField(e, fieldName);
        }
        if ("EMPLOYEE_CONTACT".equalsIgnoreCase(fieldPath)) {
            EmployeeContactDetails c = contactRepo.findByEmployeeId(employeeId).orElse(null);
            if (c == null) return null;
            return readField(c, fieldName);
        }
        return null;
    }

    private void applyToEmployee(ProfileUpdateRequest r) {
        if ("EMPLOYEE".equalsIgnoreCase(r.getFieldPath())) {
            Employee e = employeeRepo.findById(r.getEmployeeId()).orElseThrow(() -> new IllegalArgumentException("Employee not found"));
            writeField(e, r.getFieldName(), r.getNewValue());
            employeeRepo.save(e);
        } else if ("EMPLOYEE_CONTACT".equalsIgnoreCase(r.getFieldPath())) {
            EmployeeContactDetails c = contactRepo.findByEmployeeId(r.getEmployeeId())
                .orElseGet(() -> { EmployeeContactDetails nc = new EmployeeContactDetails(); nc.setEmployeeId(r.getEmployeeId()); return nc; });
            writeField(c, r.getFieldName(), r.getNewValue());
            contactRepo.save(c);
        }
    }

    private String readField(Object target, String name) {
        try {
            Field f = findField(target.getClass(), name);
            f.setAccessible(true);
            Object v = f.get(target);
            return v == null ? null : v.toString();
        } catch (Exception e) { return null; }
    }

    private void writeField(Object target, String name, String value) {
        try {
            Field f = findField(target.getClass(), name);
            f.setAccessible(true);
            Class<?> t = f.getType();
            if (t == String.class) f.set(target, value);
            else if (t == Long.class || t == long.class) f.set(target, value == null ? null : Long.valueOf(value));
            else if (t == Integer.class || t == int.class) f.set(target, value == null ? null : Integer.valueOf(value));
            else f.set(target, value);
        } catch (Exception e) {
            throw new IllegalArgumentException("Cannot write field " + name + " on " + target.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }

    private Field findField(Class<?> c, String name) throws NoSuchFieldException {
        for (Class<?> k = c; k != null; k = k.getSuperclass()) {
            try { return k.getDeclaredField(name); } catch (NoSuchFieldException ignore) {}
        }
        throw new NoSuchFieldException(name);
    }
}
