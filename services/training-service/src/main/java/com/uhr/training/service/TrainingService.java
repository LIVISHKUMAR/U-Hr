package com.uhr.training.service;

import com.uhr.training.entity.*;
import com.uhr.training.exception.ResourceNotFoundException;
import com.uhr.training.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TrainingService {

    private final TrainingProgramRepository programRepository;
    private final TrainingNominationRepository nominationRepository;
    private final CourseRepository courseRepository;

    // --- Programs ---

    public List<TrainingProgram> getAllPrograms() {
        return programRepository.findAll();
    }

    public TrainingProgram getProgramById(UUID id) {
        return programRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("TrainingProgram not found with id: " + id));
    }

    public TrainingProgram createProgram(TrainingProgram program) {
        program.setStatus(TrainingProgram.ProgramStatus.PLANNED);
        return programRepository.save(program);
    }

    public TrainingProgram updateProgram(UUID id, TrainingProgram updated) {
        TrainingProgram existing = getProgramById(id);
        existing.setTitle(updated.getTitle());
        existing.setDescription(updated.getDescription());
        existing.setMode(updated.getMode());
        existing.setCategory(updated.getCategory());
        existing.setStartDate(updated.getStartDate());
        existing.setEndDate(updated.getEndDate());
        existing.setDurationHours(updated.getDurationHours());
        existing.setMaxParticipants(updated.getMaxParticipants());
        existing.setBudget(updated.getBudget());
        existing.setStatus(updated.getStatus());
        return programRepository.save(existing);
    }

    public void deleteProgram(UUID id) {
        getProgramById(id);
        programRepository.deleteById(id);
    }

    public List<TrainingProgram> getProgramsByCompany(UUID companyId) {
        return programRepository.findByCompanyId(companyId);
    }

    // --- Nominations ---

    public List<TrainingNomination> getAllNominations() {
        return nominationRepository.findAll();
    }

    public TrainingNomination getNominationById(UUID id) {
        return nominationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("TrainingNomination not found with id: " + id));
    }

    public TrainingNomination createNomination(TrainingNomination nomination) {
        nomination.setStatus(TrainingNomination.NominationStatus.NOMINATED);
        return nominationRepository.save(nomination);
    }

    @Transactional
    public TrainingNomination approveNomination(UUID id) {
        TrainingNomination nomination = getNominationById(id);
        nomination.setStatus(TrainingNomination.NominationStatus.APPROVED);
        return nominationRepository.save(nomination);
    }

    @Transactional
    public TrainingNomination completeNomination(UUID id, Double score, String certificateUrl) {
        TrainingNomination nomination = getNominationById(id);
        nomination.setStatus(TrainingNomination.NominationStatus.COMPLETED);
        nomination.setScore(score);
        nomination.setCertificateUrl(certificateUrl);
        return nominationRepository.save(nomination);
    }

    @Transactional
    public TrainingNomination dropNomination(UUID id) {
        TrainingNomination nomination = getNominationById(id);
        nomination.setStatus(TrainingNomination.NominationStatus.DROPPED);
        return nominationRepository.save(nomination);
    }

    public List<TrainingNomination> getNominationsByProgram(UUID programId) {
        return nominationRepository.findByProgramId(programId);
    }

    public List<TrainingNomination> getNominationsByEmployee(UUID employeeId) {
        return nominationRepository.findByEmployeeId(employeeId);
    }

    // --- Courses ---

    public List<Course> getAllCourses() {
        return courseRepository.findAll();
    }

    public Course getCourseById(UUID id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + id));
    }

    public Course createCourse(Course course) {
        return courseRepository.save(course);
    }

    public Course updateCourse(UUID id, Course updated) {
        Course existing = getCourseById(id);
        existing.setTitle(updated.getTitle());
        existing.setDescription(updated.getDescription());
        existing.setCategory(updated.getCategory());
        existing.setDurationHours(updated.getDurationHours());
        existing.setIsMandatory(updated.getIsMandatory());
        existing.setSkillTags(updated.getSkillTags());
        existing.setContentUrl(updated.getContentUrl());
        return courseRepository.save(existing);
    }

    public void deleteCourse(UUID id) {
        getCourseById(id);
        courseRepository.deleteById(id);
    }

    public List<Course> getCoursesByCompany(UUID companyId) {
        return courseRepository.findByCompanyId(companyId);
    }
}
