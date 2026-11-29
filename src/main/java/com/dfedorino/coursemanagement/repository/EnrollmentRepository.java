package com.dfedorino.coursemanagement.repository;

import com.dfedorino.coursemanagement.domain.course.EnrollmentEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EnrollmentRepository extends JpaRepository<EnrollmentEntity, Long> {

    boolean existsByCourseId(Long courseId);
}