package com.dfedorino.coursemanagement.dto.profile;

import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(
    @Size(max = 5000, message = "bio too long")
    String bio,

    @Size(max = 255)
    String avatarUrl
) {}