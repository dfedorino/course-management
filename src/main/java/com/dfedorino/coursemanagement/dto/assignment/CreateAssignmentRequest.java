package com.dfedorino.coursemanagement.dto.assignment;

import java.time.LocalDateTime;

public record CreateAssignmentRequest(
    Long lessonId,
    String title,
    String description,
    LocalDateTime dueDate,
    Integer maxScore
) {}