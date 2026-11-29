package com.dfedorino.coursemanagement.dto.quiz;

public record CreateLessonQuizRequest(Long lessonId, String title, Integer timeLimit) {}
