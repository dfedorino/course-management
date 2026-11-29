package com.dfedorino.coursemanagement.dto.module;

public record ModuleDto(
    Long id,
    Long courseId,
    String courseTitle,
    String title,
    Integer orderIndex,
    String description
) {}