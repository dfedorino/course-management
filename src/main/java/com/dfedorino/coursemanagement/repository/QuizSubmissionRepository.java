package com.dfedorino.coursemanagement.repository;

import com.dfedorino.coursemanagement.domain.quiz.QuizSubmissionEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuizSubmissionRepository extends JpaRepository<QuizSubmissionEntity, Long> {

    List<QuizSubmissionEntity> findAllByQuizIdAndStudentDeletedAtIsNull(Long quizId);

    List<QuizSubmissionEntity> findAllByStudentIdAndStudentDeletedAtIsNull(Long studentId);
}