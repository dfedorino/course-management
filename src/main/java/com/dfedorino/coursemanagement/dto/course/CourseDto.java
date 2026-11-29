package com.dfedorino.coursemanagement.dto.course;

import java.time.LocalDate;
import java.util.Set;

public record CourseDto(
    Long id,
    String title,
    String description,
    Integer duration,
    LocalDate startDate,
    Long categoryId,
    String categoryName,
    Long teacherId,
    String teacherName,
    Set<Long> tagIds
) {}