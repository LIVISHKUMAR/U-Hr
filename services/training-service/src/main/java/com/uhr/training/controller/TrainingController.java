package com.uhr.training.controller;

import com.uhr.training.entity.*;
import com.uhr.training.service.TrainingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/training")
@RequiredArgsConstructor
public class TrainingController {

    private final TrainingService trainingService;

    // --- Stats ---

    @GetMapping("/stats")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<Map<String, Object>> getStats(@RequestParam UUID companyId) {
        return ResponseEntity.ok(trainingService.getStats(companyId));
    }

    @GetMapping("/nominations/summary")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<List<Map<String, Object>>> getNominationsSummary(@RequestParam UUID companyId) {
        return ResponseEntity.ok(trainingService.getNominationsByProgramSummary(companyId));
    }

    // --- Programs ---

    @GetMapping("/programs")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<List<TrainingProgram>> getAllPrograms() {
        return ResponseEntity.ok(trainingService.getAllPrograms());
    }

    @GetMapping("/programs/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<TrainingProgram> getProgramById(@PathVariable UUID id) {
        return ResponseEntity.ok(trainingService.getProgramById(id));
    }

    @PostMapping("/programs")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<TrainingProgram> createProgram(@Valid @RequestBody TrainingProgram program) {
        return ResponseEntity.status(HttpStatus.CREATED).body(trainingService.createProgram(program));
    }

    @PutMapping("/programs/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<TrainingProgram> updateProgram(@PathVariable UUID id, @Valid @RequestBody TrainingProgram program) {
        return ResponseEntity.ok(trainingService.updateProgram(id, program));
    }

    @DeleteMapping("/programs/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<Void> deleteProgram(@PathVariable UUID id) {
        trainingService.deleteProgram(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/programs/company/{companyId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<List<TrainingProgram>> getProgramsByCompany(@PathVariable UUID companyId) {
        return ResponseEntity.ok(trainingService.getProgramsByCompany(companyId));
    }

    // --- Nominations ---

    @GetMapping("/nominations")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<List<TrainingNomination>> getAllNominations() {
        return ResponseEntity.ok(trainingService.getAllNominations());
    }

    @GetMapping("/nominations/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<TrainingNomination> getNominationById(@PathVariable UUID id) {
        return ResponseEntity.ok(trainingService.getNominationById(id));
    }

    @PostMapping("/nominations")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<TrainingNomination> createNomination(@Valid @RequestBody TrainingNomination nomination) {
        return ResponseEntity.status(HttpStatus.CREATED).body(trainingService.createNomination(nomination));
    }

    @PutMapping("/nominations/{id}/approve")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<TrainingNomination> approveNomination(@PathVariable UUID id) {
        return ResponseEntity.ok(trainingService.approveNomination(id));
    }

    @PutMapping("/nominations/{id}/complete")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<TrainingNomination> completeNomination(
            @PathVariable UUID id,
            @RequestParam(required = false) Double score,
            @RequestParam(required = false) String certificateUrl) {
        return ResponseEntity.ok(trainingService.completeNomination(id, score, certificateUrl));
    }

    @PutMapping("/nominations/{id}/drop")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<TrainingNomination> dropNomination(@PathVariable UUID id) {
        return ResponseEntity.ok(trainingService.dropNomination(id));
    }

    @GetMapping("/nominations/program/{programId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<List<TrainingNomination>> getNominationsByProgram(@PathVariable UUID programId) {
        return ResponseEntity.ok(trainingService.getNominationsByProgram(programId));
    }

    @GetMapping("/nominations/employee/{employeeId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<TrainingNomination>> getNominationsByEmployee(@PathVariable UUID employeeId) {
        return ResponseEntity.ok(trainingService.getNominationsByEmployee(employeeId));
    }

    // --- Courses ---

    @GetMapping("/courses")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<List<Course>> getAllCourses() {
        return ResponseEntity.ok(trainingService.getAllCourses());
    }

    @GetMapping("/courses/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<Course> getCourseById(@PathVariable UUID id) {
        return ResponseEntity.ok(trainingService.getCourseById(id));
    }

    @PostMapping("/courses")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<Course> createCourse(@Valid @RequestBody Course course) {
        return ResponseEntity.status(HttpStatus.CREATED).body(trainingService.createCourse(course));
    }

    @PutMapping("/courses/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER')")
    public ResponseEntity<Course> updateCourse(@PathVariable UUID id, @Valid @RequestBody Course course) {
        return ResponseEntity.ok(trainingService.updateCourse(id, course));
    }

    @DeleteMapping("/courses/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<Void> deleteCourse(@PathVariable UUID id) {
        trainingService.deleteCourse(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/courses/company/{companyId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','HR_MANAGER','HR_EXECUTIVE')")
    public ResponseEntity<List<Course>> getCoursesByCompany(@PathVariable UUID companyId) {
        return ResponseEntity.ok(trainingService.getCoursesByCompany(companyId));
    }
}
