package com.dfedorino.coursemanagement.dto.assignment;

public record GradeSubmissionRequest(
    Long graderId,
    Integer score,
    String feedback
) {}