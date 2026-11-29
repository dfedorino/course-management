package com.dfedorino.coursemanagement.dto.review;

public record CreateCourseReviewRequest(
    Long courseId,
    Long studentId,
    Integer rating,
    String comment
) {}