package com.dfedorino.coursemanagement.dto.review;

import java.time.LocalDateTime;

public record CourseReviewDto(
    Long id,
    Long courseId,
    String courseTitle,
    Long studentId,
    String studentName,
    Integer rating,
    String comment,
    LocalDateTime createdAt
) {}