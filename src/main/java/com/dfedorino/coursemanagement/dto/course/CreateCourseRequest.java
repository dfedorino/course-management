package com.dfedorino.coursemanagement.dto.course;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.Set;

public record CreateCourseRequest(
    @NotBlank(message = "title must not be blank")
    @Size(max = 255)
    String title,

    @Size(max = 5000, message = "description too long")
    String description,

    @Positive(message = "duration must be positive")
    Integer duration,

    LocalDate startDate,

    Long categoryId,
    Long teacherId,
    Set<Long> tagIds
) {}