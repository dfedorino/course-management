package com.dfedorino.coursemanagement.dto.review;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

public record UpdateCourseReviewRequest(
    @Min(value = 1, message = "rating must be >= 1")
    @Max(value = 5, message = "rating must be <= 5")
    Integer rating,

    @Size(max = 5_000, message = "comment too long")
    String comment
) {}