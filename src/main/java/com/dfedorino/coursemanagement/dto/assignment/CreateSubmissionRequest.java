package com.dfedorino.coursemanagement.dto.assignment;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateSubmissionRequest(
    @NotNull(message = "assignmentId must not be null")
    Long assignmentId,

    @NotNull(message = "studentId must not be null")
    Long studentId,

    @Size(max = 50_000, message = "content too long")
    String content
) {}