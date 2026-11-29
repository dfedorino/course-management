package com.dfedorino.coursemanagement.controller;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.dfedorino.coursemanagement.dto.assignment.AssignmentDto;
import com.dfedorino.coursemanagement.dto.assignment.CreateAssignmentRequest;
import com.dfedorino.coursemanagement.dto.assignment.UpdateAssignmentRequest;
import com.dfedorino.coursemanagement.dto.course.CourseDto;
import com.dfedorino.coursemanagement.dto.course.CreateCourseRequest;
import com.dfedorino.coursemanagement.dto.lesson.CreateLessonRequest;
import com.dfedorino.coursemanagement.dto.lesson.LessonDto;
import com.dfedorino.coursemanagement.dto.module.CreateModuleRequest;
import com.dfedorino.coursemanagement.dto.module.ModuleDto;
import com.dfedorino.coursemanagement.service.AssignmentService;
import com.dfedorino.coursemanagement.service.CourseService;
import com.dfedorino.coursemanagement.service.LessonService;
import com.dfedorino.coursemanagement.service.ModuleService;
import java.time.LocalDateTime;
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
class AssignmentControllerTest {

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
    @Autowired
    AssignmentService assignmentService;

    private LessonDto createLesson() {
        CourseDto course = courseService.createCourse(
            new CreateCourseRequest("AC-C", null, null, null, null, null, null));
        ModuleDto module = moduleService.createModule(
            new CreateModuleRequest(course.id(), "M", 1, null));
        return lessonService.createLesson(
            new CreateLessonRequest(module.id(), "L", 1, null, null));
    }

    // ---------- create ----------

    @Test
    void create_returns201() throws Exception {
        LessonDto lesson = createLesson();
        LocalDateTime due = LocalDateTime.now().plusDays(7);
        var body = new CreateAssignmentRequest(lesson.id(), "HW1", "desc", due, 100);

        mockMvc.perform(post("/api/assignments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
            .andExpect(status().isCreated())
            .andExpect(header().string("Location", containsString("/api/assignments/")))
            .andExpect(jsonPath("$.title").value("HW1"))
            .andExpect(jsonPath("$.lessonId").value(lesson.id()))
            .andExpect(jsonPath("$.maxScore").value(100));
    }

    @Test
    void create_blankTitle_returns400() throws Exception {
        LessonDto lesson = createLesson();
        String body = "{\"lessonId\":" + lesson.id() + ",\"title\":\"\"}";

        mockMvc.perform(post("/api/assignments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value(containsString("title")));
    }

    @Test
    void create_negativeMaxScore_returns400() throws Exception {
        LessonDto lesson = createLesson();
        String body = "{\"lessonId\":" + lesson.id() + ",\"title\":\"X\",\"maxScore\":-1}";

        mockMvc.perform(post("/api/assignments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isBadRequest());
    }

    @Test
    void create_missingLesson_returns404() throws Exception {
        String body = "{\"lessonId\":999,\"title\":\"X\"}";

        mockMvc.perform(post("/api/assignments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isNotFound());
    }

    // ---------- find ----------

    @Test
    void findById_existing_returns200() throws Exception {
        LessonDto lesson = createLesson();
        AssignmentDto created = assignmentService.createAssignment(
            new CreateAssignmentRequest(lesson.id(), "A", null, null, null));

        mockMvc.perform(get("/api/assignments/{id}", created.id()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(created.id()))
            .andExpect(jsonPath("$.title").value("A"));
    }

    @Test
    void findById_missing_returns404() throws Exception {
        mockMvc.perform(get("/api/assignments/{id}", 999L))
            .andExpect(status().isNotFound());
    }

    @Test
    void findByLesson_returnsList() throws Exception {
        LessonDto lesson = createLesson();
        assignmentService.createAssignment(
            new CreateAssignmentRequest(lesson.id(), "A1", null, null, 10));
        assignmentService.createAssignment(
            new CreateAssignmentRequest(lesson.id(), "A2", null, null, 20));

        mockMvc.perform(get("/api/assignments/by-lesson/{lessonId}", lesson.id()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[*].title", containsInAnyOrder("A1", "A2")));
    }

    // ---------- update ----------

    @Test
    void update_changesFields_returns200() throws Exception {
        LessonDto lesson = createLesson();
        AssignmentDto created = assignmentService.createAssignment(
            new CreateAssignmentRequest(lesson.id(), "Old", "old d", null, 100));

        mockMvc.perform(put("/api/assignments/{id}", created.id())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(
                    new UpdateAssignmentRequest("New", null, null, 50))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.title").value("New"))
            .andExpect(jsonPath("$.description").value("old d"))
            .andExpect(jsonPath("$.maxScore").value(50));
    }

    @Test
    void update_blankTitle_returns400() throws Exception {
        LessonDto lesson = createLesson();
        AssignmentDto created = assignmentService.createAssignment(
            new CreateAssignmentRequest(lesson.id(), "Keep", null, null, null));

        mockMvc.perform(put("/api/assignments/{id}", created.id())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"   \"}"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void update_missing_returns404() throws Exception {
        mockMvc.perform(put("/api/assignments/{id}", 999L)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"X\"}"))
            .andExpect(status().isNotFound());
    }

    // ---------- delete ----------

    @Test
    void delete_returns204() throws Exception {
        LessonDto lesson = createLesson();
        AssignmentDto created = assignmentService.createAssignment(
            new CreateAssignmentRequest(lesson.id(), "Del", null, null, null));

        mockMvc.perform(delete("/api/assignments/{id}", created.id()))
            .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/assignments/{id}", created.id()))
            .andExpect(status().isNotFound());
    }

    @Test
    void delete_missing_returns404() throws Exception {
        mockMvc.perform(delete("/api/assignments/{id}", 999L))
            .andExpect(status().isNotFound());
    }
}