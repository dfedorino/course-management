package com.dfedorino.coursemanagement.repository;

import com.dfedorino.coursemanagement.domain.quiz.CourseQuizEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseQuizRepository extends JpaRepository<CourseQuizEntity, Long> {

}