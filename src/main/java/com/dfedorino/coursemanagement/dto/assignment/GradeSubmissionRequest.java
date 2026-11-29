package com.dfedorino.coursemanagement.dto.assignment;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record GradeSubmissionRequest(
    @NotNull(message = "graderId must not be null")
    Long graderId,

    @NotNull(message = "score must not be null")
    @PositiveOrZero(message = "score must be >= 0")
    Integer score,

    @Size(max = 10_000, message = "feedback too long")
    String feedback
) {}