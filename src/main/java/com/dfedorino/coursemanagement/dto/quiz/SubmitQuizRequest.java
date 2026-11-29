package com.dfedorino.coursemanagement.dto.quiz;

import java.util.Map;
import java.util.Set;

public record SubmitQuizRequest(
    Long quizId,
    Long studentId,
    Map<Long, Set<Long>> answers
) {}