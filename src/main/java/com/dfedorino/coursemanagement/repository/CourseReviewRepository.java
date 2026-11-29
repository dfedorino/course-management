package com.dfedorino.coursemanagement.repository;

import com.dfedorino.coursemanagement.domain.review.CourseReviewEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseReviewRepository extends JpaRepository<CourseReviewEntity, Long> {

    boolean existsByCourseId(Long courseId);
}