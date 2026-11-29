package com.dfedorino.coursemanagement.dto.quiz;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateQuestionRequest(
    @NotBlank(message = "text must not be blank")
    @Size(max = 5_000)
    String text,

    @NotBlank(message = "type must not be blank")
    @Pattern(regexp = "SINGLE_CHOICE|MULTIPLE_CHOICE",
        message = "type must be SINGLE_CHOICE or MULTIPLE_CHOICE")
    String type
) {}