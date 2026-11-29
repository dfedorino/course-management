package com.dfedorino.coursemanagement.dto.quiz;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record UpdateQuizRequest(
    @Size(max = 255)
    @Pattern(regexp = ".*\\S.*", message = "title must not be blank")
    String title,

    @Positive(message = "timeLimit must be positive")
    Integer timeLimit
) {}