package com.dfedorino.coursemanagement.dto.assignment;

import java.time.LocalDateTime;

public record AssignmentDto(
    Long id,
    Long lessonId,
    String lessonTitle,
    String title,
    String description,
    LocalDateTime dueDate,
    Integer maxScore
) {}