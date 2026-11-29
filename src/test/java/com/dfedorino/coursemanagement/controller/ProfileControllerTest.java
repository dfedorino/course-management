package com.dfedorino.coursemanagement.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.dfedorino.coursemanagement.domain.user.Role;
import com.dfedorino.coursemanagement.dto.user.CreateUserRequest;
import com.dfedorino.coursemanagement.dto.user.UserDto;
import com.dfedorino.coursemanagement.service.ProfileService;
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
class ProfileControllerTest {

    @Autowired
    MockMvc mockMvc;
    @Autowired
    ObjectMapper objectMapper;
    @Autowired
    UserService userService;
    @Autowired
    ProfileService profileService;

    private UserDto createUser(String email) {
        return userService.createUser(new CreateUserRequest("U", email, Role.STUDENT));
    }

    @Test
    void find_returnsProfile() throws Exception {
        UserDto user = createUser("p-ctrl@example.com");

        mockMvc.perform(get("/api/users/{userId}/profile", user.id()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.userId").value(user.id()))
            .andExpect(jsonPath("$.bio").doesNotExist());
    }

    @Test
    void find_missingUser_returns404() throws Exception {
        mockMvc.perform(get("/api/users/{userId}/profile", 999L))
            .andExpect(status().isNotFound());
    }

    @Test
    void find_softDeletedUser_returns404() throws Exception {
        UserDto user = createUser("p-del@example.com");
        userService.deleteUser(user.id());

        mockMvc.perform(get("/api/users/{userId}/profile", user.id()))
            .andExpect(status().isNotFound());
    }

    @Test
    void update_returns200() throws Exception {
        UserDto user = createUser("p-upd@example.com");
        String body = """
            {"bio":"Hello","avatarUrl":"http://a.png"}
            """;

        mockMvc.perform(put("/api/users/{userId}/profile", user.id())
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.bio").value("Hello"))
            .andExpect(jsonPath("$.avatarUrl").value("http://a.png"));
    }

    @Test
    void update_invalidBio_returns400() throws Exception {
        UserDto user = createUser("p-inv@example.com");
        String body = "{\"bio\":\"" + "x".repeat(5001) + "\"}";

        mockMvc.perform(put("/api/users/{userId}/profile", user.id())
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isBadRequest());
    }

    @Test
    void update_missingUser_returns404() throws Exception {
        mockMvc.perform(put("/api/users/{userId}/profile", 999L)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"bio\":\"x\"}"))
            .andExpect(status().isNotFound());
    }
}