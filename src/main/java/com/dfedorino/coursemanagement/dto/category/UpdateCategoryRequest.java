package com.dfedorino.coursemanagement.dto.category;

import jakarta.validation.constraints.Size;

public record UpdateCategoryRequest(
    @Size(max = 255) String name
) {}