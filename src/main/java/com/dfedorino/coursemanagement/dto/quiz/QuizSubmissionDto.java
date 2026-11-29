package com.dfedorino.coursemanagement.dto.quiz;

import java.time.LocalDateTime;

public record QuizSubmissionDto(
    Long id,
    Long quizId,
    String quizTitle,
    Long studentId,
    String studentName,
    Integer score,
    LocalDateTime takenAt
) {}