package com.dfedorino.coursemanagement.dto.assignment;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record CreateAssignmentRequest(
    @NotNull(message = "lessonId must not be null")
    Long lessonId,

    @NotBlank(message = "title must not be blank")
    @Size(max = 255)
    String title,

    @Size(max = 10_000, message = "description too long")
    String description,

    LocalDateTime dueDate,

    @PositiveOrZero(message = "maxScore must be >= 0")
    Integer maxScore
) {}