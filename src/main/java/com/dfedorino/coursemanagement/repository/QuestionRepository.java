package com.dfedorino.coursemanagement.repository;

import com.dfedorino.coursemanagement.domain.quiz.QuestionEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuestionRepository extends JpaRepository<QuestionEntity, Long> {

    List<QuestionEntity> findAllByQuizId(Long quizId);
}