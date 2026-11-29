package com.dfedorino.coursemanagement.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.dfedorino.coursemanagement.domain.user.Role;
import com.dfedorino.coursemanagement.dto.user.CreateUserRequest;
import com.dfedorino.coursemanagement.dto.user.UserDto;
import com.dfedorino.coursemanagement.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class UserControllerTest {

    @Autowired
    MockMvc mockMvc;
    @Autowired
    ObjectMapper objectMapper;
    @Autowired
    UserService userService;

    @Test
    void create_returns201AndLocation() throws Exception {
        var body = new CreateUserRequest("Alice", "alice-ctrl@example.com", Role.STUDENT);

        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
            .andExpect(status().isCreated())
            .andExpect(header().exists("Location"))
            .andExpect(jsonPath("$.id").isNumber())
            .andExpect(jsonPath("$.email").value("alice-ctrl@example.com"))
            .andExpect(jsonPath("$.role").value("STUDENT"));
    }

    @Test
    void create_invalidEmail_returns400() throws Exception {
        var body = new CreateUserRequest("A", "not-an-email", Role.STUDENT);

        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("email")));
    }

    @Test
    void create_duplicateEmail_returns409() throws Exception {
        userService.createUser(new CreateUserRequest("X", "dup-ctrl@example.com", Role.STUDENT));
        var body = new CreateUserRequest("Y", "dup-ctrl@example.com", Role.STUDENT);

        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void findById_existing_returns200() throws Exception {
        UserDto user = userService.createUser(
            new CreateUserRequest("B", "b-ctrl@example.com", Role.STUDENT));

        mockMvc.perform(get("/api/users/{id}", user.id()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(user.id()))
            .andExpect(jsonPath("$.email").value("b-ctrl@example.com"));
    }

    @Test
    void findById_missing_returns404() throws Exception {
        mockMvc.perform(get("/api/users/{id}", 999L))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status").value(404))
            .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("999")));
    }

    @Test
    void findById_softDeleted_returns404() throws Exception {
        UserDto user = userService.createUser(
            new CreateUserRequest("C", "c-ctrl@example.com", Role.STUDENT));
        userService.deleteUser(user.id());

        mockMvc.perform(get("/api/users/{id}", user.id()))
            .andExpect(status().isNotFound());
    }

    @Test
    void findAll_returnsList() throws Exception {
        userService.createUser(new CreateUserRequest("D1", "d1-ctrl@example.com", Role.STUDENT));
        userService.createUser(new CreateUserRequest("D2", "d2-ctrl@example.com", Role.STUDENT));

        mockMvc.perform(get("/api/users"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void findByEmail_existing_returns200() throws Exception {
        userService.createUser(new CreateUserRequest("E", "e-ctrl@example.com", Role.STUDENT));

        mockMvc.perform(get("/api/users/by-email/{email}", "e-ctrl@example.com"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.email").value("e-ctrl@example.com"));
    }

    @Test
    void update_returns200() throws Exception {
        UserDto user = userService.createUser(
            new CreateUserRequest("F", "f-ctrl@example.com", Role.STUDENT));

        String body = """
            {"name":"Updated","role":"TEACHER"}
            """;

        mockMvc.perform(put("/api/users/{id}", user.id())
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("Updated"))
            .andExpect(jsonPath("$.role").value("TEACHER"))
            .andExpect(jsonPath("$.email").value("f-ctrl@example.com"));
    }

    @Test
    void delete_returns204() throws Exception {
        UserDto user = userService.createUser(
            new CreateUserRequest("G", "g-ctrl@example.com", Role.STUDENT));

        mockMvc.perform(delete("/api/users/{id}", user.id()))
            .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/users/{id}", user.id()))
            .andExpect(status().isNotFound());
    }
}