package com.dfedorino.coursemanagement.dto.user;

import com.dfedorino.coursemanagement.domain.user.Role;

public record UserDto(Long id, String name, String email, Role role) {

}