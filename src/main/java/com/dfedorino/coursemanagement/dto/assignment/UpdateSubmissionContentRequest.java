package com.dfedorino.coursemanagement.dto.assignment;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateSubmissionContentRequest(
    @NotNull(message = "content must not be null")
    @Size(max = 50_000, message = "content too long")
    String content
) {}