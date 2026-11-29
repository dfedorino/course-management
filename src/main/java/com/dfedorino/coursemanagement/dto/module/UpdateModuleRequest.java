package com.dfedorino.coursemanagement.dto.module;

public record UpdateModuleRequest(
    String title,
    Integer orderIndex,
    String description
) {}