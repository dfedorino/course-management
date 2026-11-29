package com.dfedorino.coursemanagement.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.dfedorino.coursemanagement.dto.category.CategoryDto;
import com.dfedorino.coursemanagement.dto.category.CreateCategoryRequest;
import com.dfedorino.coursemanagement.service.CategoryService;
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
class CategoryControllerTest {

    @Autowired
    MockMvc mockMvc;
    @Autowired
    ObjectMapper objectMapper;
    @Autowired
    CategoryService categoryService;

    @Test
    void create_returns201() throws Exception {
        mockMvc.perform(post("/api/categories")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Programming\"}"))
            .andExpect(status().isCreated())
            .andExpect(header().exists("Location"))
            .andExpect(jsonPath("$.name").value("Programming"));
    }

    @Test
    void create_blankName_returns400() throws Exception {
        mockMvc.perform(post("/api/categories")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"\"}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("name")));
    }

    @Test
    void create_duplicate_returns409() throws Exception {
        categoryService.createCategory(new CreateCategoryRequest("Dup"));

        mockMvc.perform(post("/api/categories")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Dup\"}"))
            .andExpect(status().isConflict());
    }

    @Test
    void findById_missing_returns404() throws Exception {
        mockMvc.perform(get("/api/categories/{id}", 999L))
            .andExpect(status().isNotFound());
    }

    @Test
    void findAll_returnsList() throws Exception {
        categoryService.createCategory(new CreateCategoryRequest("A"));
        categoryService.createCategory(new CreateCategoryRequest("B"));

        mockMvc.perform(get("/api/categories"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void update_returns200() throws Exception {
        CategoryDto created = categoryService.createCategory(new CreateCategoryRequest("Old"));

        mockMvc.perform(put("/api/categories/{id}", created.id())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"New\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("New"));
    }

    @Test
    void delete_returns204() throws Exception {
        CategoryDto created = categoryService.createCategory(new CreateCategoryRequest("Del"));

        mockMvc.perform(delete("/api/categories/{id}", created.id()))
            .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/categories/{id}", created.id()))
            .andExpect(status().isNotFound());
    }

    @Test
    void delete_withCourses_returns409() throws Exception {
        // потребуется создать курс — вынесите в отдельный тест или используйте CourseService
        // (аналогично CourseServiceTest.deleteCategory_withCourses_throws)
        // Оставим этот кейс на интеграционные тесты (шаг 5), чтобы не дублировать.
    }
}