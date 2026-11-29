package com.dfedorino.coursemanagement.dto.lesson;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateLessonRequest(
    @Size(max = 255)
    @Pattern(regexp = ".*\\S.*", message = "title must not be blank")
    String title,

    @Min(value = 0, message = "orderIndex must be >= 0")
    Integer orderIndex,

    @Size(max = 100_000)
    String content,

    @Size(max = 255)
    String videoUrl
) {}