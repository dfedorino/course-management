package com.dfedorino.coursemanagement.repository;

import com.dfedorino.coursemanagement.domain.quiz.QuizEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuizRepository extends JpaRepository<QuizEntity, Long> {

}