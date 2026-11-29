package com.dfedorino.coursemanagement.dto.quiz;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateAnswerOptionRequest(
    @NotBlank(message = "text must not be blank")
    @Size(max = 5_000)
    String text,

    @NotNull(message = "isCorrect must not be null")
    Boolean isCorrect
) {}