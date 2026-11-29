package com.dfedorino.coursemanagement.dto.review;

public record UpdateCourseReviewRequest(
    Integer rating,
    String comment
) {}