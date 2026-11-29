package com.dfedorino.coursemanagement.repository;

import com.dfedorino.coursemanagement.domain.review.CourseReviewEntity;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseReviewRepository extends JpaRepository<CourseReviewEntity, Long> {

    boolean existsByCourseId(Long courseId);

    boolean existsByStudentIdAndCourseId(Long studentId, Long courseId);

    Optional<CourseReviewEntity> findByStudentIdAndCourseId(Long studentId, Long courseId);

    List<CourseReviewEntity> findAllByCourseIdAndStudentDeletedAtIsNull(Long courseId);

    List<CourseReviewEntity> findAllByStudentIdAndStudentDeletedAtIsNull(Long studentId);
}