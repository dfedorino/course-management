package com.dfedorino.coursemanagement.dto.user;

import com.dfedorino.coursemanagement.domain.user.Role;

public record UpdateUserRequest(String name, String email, Role role) {

}