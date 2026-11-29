package com.dfedorino.coursemanagement.dto.quiz;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CreateCourseQuizRequest(
    @NotNull(message = "courseId must not be null")
    Long courseId,

    @NotBlank(message = "title must not be blank")
    @Size(max = 255)
    String title,

    @Positive(message = "timeLimit must be positive")
    Integer timeLimit
) {}