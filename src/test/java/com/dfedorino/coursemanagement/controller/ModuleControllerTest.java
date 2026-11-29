package com.dfedorino.coursemanagement.controller;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.dfedorino.coursemanagement.dto.course.CourseDto;
import com.dfedorino.coursemanagement.dto.course.CreateCourseRequest;
import com.dfedorino.coursemanagement.dto.module.CreateModuleRequest;
import com.dfedorino.coursemanagement.dto.module.ModuleDto;
import com.dfedorino.coursemanagement.dto.module.UpdateModuleRequest;
import com.dfedorino.coursemanagement.service.CourseService;
import com.dfedorino.coursemanagement.service.ModuleService;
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
class ModuleControllerTest {

    @Autowired
    MockMvc mockMvc;
    @Autowired
    ObjectMapper objectMapper;
    @Autowired
    CourseService courseService;
    @Autowired
    ModuleService moduleService;

    private CourseDto createCourse(String title) {
        return courseService.createCourse(
            new CreateCourseRequest(title, null, null, null, null, null, null));
    }

    @Test
    void create_returns201() throws Exception {
        CourseDto course = createCourse("MC-C1");
        var body = new CreateModuleRequest(course.id(), "M1", 1, "desc");

        mockMvc.perform(post("/api/modules")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
            .andExpect(status().isCreated())
            .andExpect(header().string("Location", containsString("/api/modules/")))
            .andExpect(jsonPath("$.title").value("M1"))
            .andExpect(jsonPath("$.orderIndex").value(1))
            .andExpect(jsonPath("$.courseId").value(course.id()));
    }

    @Test
    void create_blankTitle_returns400() throws Exception {
        CourseDto course = createCourse("MC-C2");
        String body = "{\"courseId\":" + course.id() + ",\"title\":\"\",\"orderIndex\":1}";

        mockMvc.perform(post("/api/modules")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value(containsString("title")));
    }

    @Test
    void create_negativeOrderIndex_returns400() throws Exception {
        CourseDto course = createCourse("MC-C3");
        String body = "{\"courseId\":" + course.id() + ",\"title\":\"M\",\"orderIndex\":-1}";

        mockMvc.perform(post("/api/modules")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isBadRequest());
    }

    @Test
    void create_missingCourse_returns404() throws Exception {
        String body = "{\"courseId\":999,\"title\":\"M\",\"orderIndex\":1}";

        mockMvc.perform(post("/api/modules")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isNotFound());
    }

    @Test
    void findByCourse_sortedByOrderIndex() throws Exception {
        CourseDto course = createCourse("MC-C4");
        moduleService.createModule(new CreateModuleRequest(course.id(), "M3", 3, null));
        moduleService.createModule(new CreateModuleRequest(course.id(), "M1", 1, null));
        moduleService.createModule(new CreateModuleRequest(course.id(), "M2", 2, null));

        mockMvc.perform(get("/api/modules/by-course/{courseId}", course.id()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[*].title", contains("M1", "M2", "M3")));
    }

    @Test
    void findById_missing_returns404() throws Exception {
        mockMvc.perform(get("/api/modules/{id}", 999L))
            .andExpect(status().isNotFound());
    }

    @Test
    void update_returns200() throws Exception {
        CourseDto course = createCourse("MC-C5");
        ModuleDto created = moduleService.createModule(
            new CreateModuleRequest(course.id(), "Old", 1, "d"));

        mockMvc.perform(put("/api/modules/{id}", created.id())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(
                    new UpdateModuleRequest("New", 5, null))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.title").value("New"))
            .andExpect(jsonPath("$.orderIndex").value(5))
            .andExpect(jsonPath("$.description").value("d"));
    }

    @Test
    void delete_returns204() throws Exception {
        CourseDto course = createCourse("MC-C6");
        ModuleDto created = moduleService.createModule(
            new CreateModuleRequest(course.id(), "M", 1, null));

        mockMvc.perform(delete("/api/modules/{id}", created.id()))
            .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/modules/{id}", created.id()))
            .andExpect(status().isNotFound());
    }
}