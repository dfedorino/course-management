package com.dfedorino.coursemanagement.dto.lesson;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateLessonRequest(
    @NotNull(message = "moduleId must not be null")
    Long moduleId,

    @NotBlank(message = "title must not be blank")
    @Size(max = 255)
    String title,

    @NotNull(message = "orderIndex must not be null")
    @Min(value = 0, message = "orderIndex must be >= 0")
    Integer orderIndex,

    @Size(max = 100_000)
    String content,

    @Size(max = 255)
    String videoUrl
) {}