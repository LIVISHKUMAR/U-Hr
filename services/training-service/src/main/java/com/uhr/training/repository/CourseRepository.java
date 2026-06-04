package com.uhr.training.repository;

import com.uhr.training.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface CourseRepository extends JpaRepository<Course, UUID> {
    List<Course> findByCompanyId(UUID companyId);
    List<Course> findByCategory(String category);
    List<Course> findByIsMandatory(Boolean isMandatory);
}
