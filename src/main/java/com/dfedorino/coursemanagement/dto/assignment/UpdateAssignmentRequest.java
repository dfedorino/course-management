package com.dfedorino.coursemanagement.dto.assignment;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record UpdateAssignmentRequest(
    @Size(max = 255)
    @Pattern(regexp = ".*\\S.*", message = "title must not be blank")
    String title,

    @Size(max = 10_000, message = "description too long")
    String description,

    LocalDateTime dueDate,

    @PositiveOrZero(message = "maxScore must be >= 0")
    Integer maxScore
) {}