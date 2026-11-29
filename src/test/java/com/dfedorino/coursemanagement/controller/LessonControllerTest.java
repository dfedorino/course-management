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
import com.dfedorino.coursemanagement.dto.lesson.CreateLessonRequest;
import com.dfedorino.coursemanagement.dto.lesson.LessonDto;
import com.dfedorino.coursemanagement.dto.lesson.UpdateLessonRequest;
import com.dfedorino.coursemanagement.dto.module.CreateModuleRequest;
import com.dfedorino.coursemanagement.dto.module.ModuleDto;
import com.dfedorino.coursemanagement.service.CourseService;
import com.dfedorino.coursemanagement.service.LessonService;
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
class LessonControllerTest {

    @Autowired
    MockMvc mockMvc;
    @Autowired
    ObjectMapper objectMapper;
    @Autowired
    CourseService courseService;
    @Autowired
    ModuleService moduleService;
    @Autowired
    LessonService lessonService;

    private ModuleDto createModule() {
        CourseDto course = courseService.createCourse(
            new CreateCourseRequest("LC-C", null, null, null, null, null, null));
        return moduleService.createModule(new CreateModuleRequest(course.id(), "M", 1, null));
    }

    @Test
    void create_returns201() throws Exception {
        ModuleDto module = createModule();
        var body = new CreateLessonRequest(module.id(), "L1", 1, "content", "http://v");

        mockMvc.perform(post("/api/lessons")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
            .andExpect(status().isCreated())
            .andExpect(header().string("Location", containsString("/api/lessons/")))
            .andExpect(jsonPath("$.title").value("L1"))
            .andExpect(jsonPath("$.moduleId").value(module.id()));
    }

    @Test
    void create_blankTitle_returns400() throws Exception {
        ModuleDto module = createModule();
        String body = "{\"moduleId\":" + module.id() + ",\"title\":\"\",\"orderIndex\":1}";

        mockMvc.perform(post("/api/lessons")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isBadRequest());
    }

    @Test
    void create_missingModule_returns404() throws Exception {
        String body = "{\"moduleId\":999,\"title\":\"L\",\"orderIndex\":1}";

        mockMvc.perform(post("/api/lessons")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isNotFound());
    }

    @Test
    void findByModule_sortedByOrderIndex() throws Exception {
        ModuleDto module = createModule();
        lessonService.createLesson(new CreateLessonRequest(module.id(), "L3", 3, null, null));
        lessonService.createLesson(new CreateLessonRequest(module.id(), "L1", 1, null, null));
        lessonService.createLesson(new CreateLessonRequest(module.id(), "L2", 2, null, null));

        mockMvc.perform(get("/api/lessons/by-module/{moduleId}", module.id()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[*].title", contains("L1", "L2", "L3")));
    }

    @Test
    void update_returns200() throws Exception {
        ModuleDto module = createModule();
        LessonDto created = lessonService.createLesson(
            new CreateLessonRequest(module.id(), "Old", 1, "old c", null));

        mockMvc.perform(put("/api/lessons/{id}", created.id())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(
                    new UpdateLessonRequest("New", null, "new c", null))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.title").value("New"))
            .andExpect(jsonPath("$.content").value("new c"))
            .andExpect(jsonPath("$.orderIndex").value(1));
    }

    @Test
    void delete_returns204() throws Exception {
        ModuleDto module = createModule();
        LessonDto created = lessonService.createLesson(
            new CreateLessonRequest(module.id(), "L", 1, null, null));

        mockMvc.perform(delete("/api/lessons/{id}", created.id()))
            .andExpect(status().isNoContent());
    }

    @Test
    void findById_missing_returns404() throws Exception {
        mockMvc.perform(get("/api/lessons/{id}", 999L))
            .andExpect(status().isNotFound());
    }
}