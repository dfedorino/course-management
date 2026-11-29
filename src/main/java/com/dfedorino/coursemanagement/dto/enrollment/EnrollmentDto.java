package com.dfedorino.coursemanagement.dto.enrollment;

import com.dfedorino.coursemanagement.domain.course.EnrollmentStatus;

import java.time.LocalDateTime;

public record EnrollmentDto(
    Long id,
    Long studentId,
    String studentName,
    Long courseId,
    String courseTitle,
    LocalDateTime enrollDate,
    EnrollmentStatus status
) {}