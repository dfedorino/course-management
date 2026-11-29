package com.dfedorino.coursemanagement.dto.quiz;

import jakarta.validation.constraints.NotNull;

import java.util.Map;
import java.util.Set;

public record SubmitQuizRequest(
    @NotNull(message = "quizId must not be null")
    Long quizId,

    @NotNull(message = "studentId must not be null")
    Long studentId,

    Map<Long, Set<Long>> answers
) {}