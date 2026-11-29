package com.dfedorino.coursemanagement.dto.quiz;

public record AnswerOptionDto(
    Long id,
    Long questionId,
    String text,
    Boolean isCorrect
) {}