package com.dfedorino.coursemanagement.repository;

import com.dfedorino.coursemanagement.domain.quiz.QuizSubmissionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuizSubmissionRepository extends JpaRepository<QuizSubmissionEntity, Long> {

}