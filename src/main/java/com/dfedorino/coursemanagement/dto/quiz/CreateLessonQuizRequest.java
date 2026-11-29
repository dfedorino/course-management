package com.dfedorino.coursemanagement.dto.quiz;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CreateLessonQuizRequest(
    @NotNull(message = "lessonId must not be null")
    Long lessonId,

    @NotBlank(message = "title must not be blank")
    @Size(max = 255)
    String title,

    @Positive(message = "timeLimit must be positive")
    Integer timeLimit
) {}