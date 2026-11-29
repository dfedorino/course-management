package com.dfedorino.coursemanagement.repository;

import com.dfedorino.coursemanagement.domain.quiz.AnswerOptionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AnswerOptionRepository extends JpaRepository<AnswerOptionEntity, Long> {

}