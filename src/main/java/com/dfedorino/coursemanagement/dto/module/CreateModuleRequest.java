package com.dfedorino.coursemanagement.dto.module;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateModuleRequest(
    @NotNull(message = "courseId must not be null")
    Long courseId,

    @NotBlank(message = "title must not be blank")
    @Size(max = 255)
    String title,

    @NotNull(message = "orderIndex must not be null")
    @Min(value = 0, message = "orderIndex must be >= 0")
    Integer orderIndex,

    @Size(max = 5000)
    String description
) {}