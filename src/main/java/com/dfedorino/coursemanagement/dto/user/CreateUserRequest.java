package com.dfedorino.coursemanagement.dto.user;

import com.dfedorino.coursemanagement.domain.user.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateUserRequest(
    @NotBlank(message = "name must not be blank")
    @Size(max = 255)
    String name,

    @NotBlank(message = "email must not be blank")
    @Email(message = "email must be valid")
    @Size(max = 255)
    String email,

    @NotNull(message = "role must not be null")
    Role role
) {}