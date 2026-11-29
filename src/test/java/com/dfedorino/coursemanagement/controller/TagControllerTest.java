package com.dfedorino.coursemanagement.controller;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.dfedorino.coursemanagement.dto.tag.CreateTagRequest;
import com.dfedorino.coursemanagement.dto.tag.TagDto;
import com.dfedorino.coursemanagement.service.TagService;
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
class TagControllerTest {

    @Autowired
    MockMvc mockMvc;
    @Autowired
    ObjectMapper objectMapper;
    @Autowired
    TagService tagService;

    // ---------- create ----------

    @Test
    void create_returns201AndLocation() throws Exception {
        mockMvc.perform(post("/api/tags")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Java\"}"))
            .andExpect(status().isCreated())
            .andExpect(header().exists("Location"))
            .andExpect(header().string("Location", containsString("/api/tags/")))
            .andExpect(jsonPath("$.id").isNumber())
            .andExpect(jsonPath("$.name").value("Java"));
    }

    @Test
    void create_blankName_returns400() throws Exception {
        mockMvc.perform(post("/api/tags")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"\"}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.message").value(containsString("name")));
    }

    @Test
    void create_duplicate_returns409() throws Exception {
        tagService.createTag(new CreateTagRequest("Spring"));

        mockMvc.perform(post("/api/tags")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Spring\"}"))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.status").value(409))
            .andExpect(jsonPath("$.message").value(containsString("Spring")));
    }

    // ---------- find ----------

    @Test
    void findById_existing_returns200() throws Exception {
        TagDto created = tagService.createTag(new CreateTagRequest("Hibernate"));

        mockMvc.perform(get("/api/tags/{id}", created.id()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(created.id()))
            .andExpect(jsonPath("$.name").value("Hibernate"));
    }

    @Test
    void findById_missing_returns404() throws Exception {
        mockMvc.perform(get("/api/tags/{id}", 999L))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status").value(404))
            .andExpect(jsonPath("$.message").value(containsString("999")));
    }

    @Test
    void findByName_existing_returns200() throws Exception {
        tagService.createTag(new CreateTagRequest("JPA"));

        mockMvc.perform(get("/api/tags/by-name/{name}", "JPA"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("JPA"));
    }

    @Test
    void findByName_missing_returns404() throws Exception {
        mockMvc.perform(get("/api/tags/by-name/{name}", "Unknown"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.message").value(containsString("Unknown")));
    }

    @Test
    void findAll_returnsList() throws Exception {
        tagService.createTag(new CreateTagRequest("A"));
        tagService.createTag(new CreateTagRequest("B"));
        tagService.createTag(new CreateTagRequest("C"));

        mockMvc.perform(get("/api/tags"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(3))
            .andExpect(jsonPath("$[*].name",
                org.hamcrest.Matchers.containsInAnyOrder("A", "B", "C")));
    }

    @Test
    void findAll_empty_returnsEmptyArray() throws Exception {
        mockMvc.perform(get("/api/tags"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(0));
    }

    // ---------- update ----------

    @Test
    void update_returns200() throws Exception {
        TagDto created = tagService.createTag(new CreateTagRequest("Old"));

        mockMvc.perform(put("/api/tags/{id}", created.id())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"New\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("New"));
    }

    @Test
    void update_nameTaken_returns409() throws Exception {
        tagService.createTag(new CreateTagRequest("Taken"));
        TagDto other = tagService.createTag(new CreateTagRequest("Other"));

        mockMvc.perform(put("/api/tags/{id}", other.id())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Taken\"}"))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void update_blankName_returns400() throws Exception {
        TagDto created = tagService.createTag(new CreateTagRequest("X"));

        mockMvc.perform(put("/api/tags/{id}", created.id())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"   \"}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value(containsString("name")));
    }

    @Test
    void update_missing_returns404() throws Exception {
        mockMvc.perform(put("/api/tags/{id}", 999L)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"New\"}"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.message").value(containsString("999")));
    }

    // ---------- delete ----------

    @Test
    void delete_returns204() throws Exception {
        TagDto created = tagService.createTag(new CreateTagRequest("Del"));

        mockMvc.perform(delete("/api/tags/{id}", created.id()))
            .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/tags/{id}", created.id()))
            .andExpect(status().isNotFound());
    }

    @Test
    void delete_missing_returns404() throws Exception {
        mockMvc.perform(delete("/api/tags/{id}", 999L))
            .andExpect(status().isNotFound());
    }
}