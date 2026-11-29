package com.dfedorino.coursemanagement.dto.assignment;

import java.time.LocalDateTime;

public record UpdateAssignmentRequest(
    String title,
    String description,
    LocalDateTime dueDate,
    Integer maxScore
) {}