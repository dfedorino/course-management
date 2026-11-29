package com.dfedorino.coursemanagement.dto.review;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateCourseReviewRequest(
    @NotNull(message = "courseId must not be null")
    Long courseId,

    @NotNull(message = "studentId must not be null")
    Long studentId,

    @NotNull(message = "rating must not be null")
    @Min(value = 1, message = "rating must be >= 1")
    @Max(value = 5, message = "rating must be <= 5")
    Integer rating,

    @Size(max = 5_000, message = "comment too long")
    String comment
) {}