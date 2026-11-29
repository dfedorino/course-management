package com.dfedorino.coursemanagement.dto.course;

import java.time.LocalDate;
import java.util.Set;

public record CreateCourseRequest(
    String title,
    String description,
    Integer duration,
    LocalDate startDate,
    Long categoryId,
    Long teacherId,
    Set<Long> tagIds
) {}