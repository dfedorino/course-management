package com.dfedorino.coursemanagement.dto.user;

import com.dfedorino.coursemanagement.domain.user.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public record UpdateUserRequest(
    @Size(max = 255) String name,
    @Email(message = "email must be valid") @Size(max = 255) String email,
    Role role
) {}