package com.dfedorino.coursemanagement.dto.course;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record UpdateCourseRequest(
    @Size(max = 255)
    @Pattern(regexp = ".*\\S.*", message = "title must not be blank")
    String title,

    @Size(max = 5000, message = "description too long")
    String description,

    @Positive(message = "duration must be positive")
    Integer duration,

    LocalDate startDate
) {}