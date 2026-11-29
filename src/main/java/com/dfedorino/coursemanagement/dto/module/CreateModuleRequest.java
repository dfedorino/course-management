package com.dfedorino.coursemanagement.dto.module;

public record CreateModuleRequest(
    Long courseId,
    String title,
    Integer orderIndex,
    String description
) {}