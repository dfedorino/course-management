package com.dfedorino.coursemanagement.repository;

import com.dfedorino.coursemanagement.domain.course.EnrollmentEntity;
import com.dfedorino.coursemanagement.domain.course.EnrollmentStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EnrollmentRepository extends JpaRepository<EnrollmentEntity, Long> {

    boolean existsByCourseId(Long courseId);

    boolean existsByUserIdAndCourseId(Long userId, Long courseId);

    List<EnrollmentEntity> findAllByUserIdAndUserDeletedAtIsNull(Long userId);

    List<EnrollmentEntity> findAllByCourseId(Long courseId);

    boolean existsByUserIdAndCourseIdAndStatus(Long userId, Long courseId, EnrollmentStatus status);
}