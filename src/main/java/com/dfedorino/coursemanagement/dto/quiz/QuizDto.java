package com.dfedorino.coursemanagement.dto.quiz;

public record QuizDto(
    Long id,
    String title,
    Integer timeLimit,
    String quizType,
    Long lessonId,
    Long moduleId,
    Long courseId
) {}