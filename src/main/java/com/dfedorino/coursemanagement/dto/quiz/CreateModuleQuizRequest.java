package com.dfedorino.coursemanagement.dto.quiz;

public record CreateModuleQuizRequest(Long moduleId, String title, Integer timeLimit) {}
