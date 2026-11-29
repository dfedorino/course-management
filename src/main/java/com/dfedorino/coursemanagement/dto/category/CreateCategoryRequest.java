package com.dfedorino.coursemanagement.dto.category;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateCategoryRequest(
    @NotBlank(message = "name must not be blank")
    @Size(max = 255)
    String name
) {}