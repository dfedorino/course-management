package com.dfedorino.coursemanagement.repository;

import com.dfedorino.coursemanagement.domain.course.CourseEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseRepository extends JpaRepository<CourseEntity, Long> {

    boolean existsByCategoryId(Long categoryId);

    boolean existsByTagsId(Long tagId);
}