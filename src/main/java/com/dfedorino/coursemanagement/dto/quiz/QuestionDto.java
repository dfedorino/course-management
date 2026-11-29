package com.dfedorino.coursemanagement.dto.quiz;

import java.util.List;

public record QuestionDto(
    Long id,
    Long quizId,
    String text,
    String type,
    List<AnswerOptionDto> options
) {}