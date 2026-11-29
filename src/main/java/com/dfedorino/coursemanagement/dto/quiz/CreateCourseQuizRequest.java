package com.dfedorino.coursemanagement.dto.quiz;

public record CreateCourseQuizRequest(Long courseId, String title, Integer timeLimit) {}
