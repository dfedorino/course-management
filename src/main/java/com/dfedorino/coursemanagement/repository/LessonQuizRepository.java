package com.dfedorino.coursemanagement.repository;

import com.dfedorino.coursemanagement.domain.quiz.LessonQuizEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LessonQuizRepository extends JpaRepository<LessonQuizEntity, Long> {

}