package com.dfedorino.coursemanagement.dto.assignment;

public record CreateSubmissionRequest(
    Long assignmentId,
    Long studentId,
    String content
) {}