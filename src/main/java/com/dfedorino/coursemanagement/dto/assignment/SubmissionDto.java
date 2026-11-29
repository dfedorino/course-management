package com.dfedorino.coursemanagement.dto.assignment;

import java.time.LocalDateTime;

public record SubmissionDto(
    Long id,
    Long assignmentId,
    String assignmentTitle,
    Long studentId,
    String studentName,
    LocalDateTime submittedAt,
    String content,
    Integer score,
    String feedback
) {}