package com.dfedorino.coursemanagement.controller;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.dfedorino.coursemanagement.domain.user.Role;
import com.dfedorino.coursemanagement.dto.assignment.AssignmentDto;
import com.dfedorino.coursemanagement.dto.assignment.CreateAssignmentRequest;
import com.dfedorino.coursemanagement.dto.assignment.CreateSubmissionRequest;
import com.dfedorino.coursemanagement.dto.assignment.GradeSubmissionRequest;
import com.dfedorino.coursemanagement.dto.assignment.SubmissionDto;
import com.dfedorino.coursemanagement.dto.assignment.UpdateSubmissionContentRequest;
import com.dfedorino.coursemanagement.dto.course.CourseDto;
import com.dfedorino.coursemanagement.dto.course.CreateCourseRequest;
import com.dfedorino.coursemanagement.dto.lesson.CreateLessonRequest;
import com.dfedorino.coursemanagement.dto.lesson.LessonDto;
import com.dfedorino.coursemanagement.dto.module.CreateModuleRequest;
import com.dfedorino.coursemanagement.dto.module.ModuleDto;
import com.dfedorino.coursemanagement.dto.user.CreateUserRequest;
import com.dfedorino.coursemanagement.dto.user.UserDto;
import com.dfedorino.coursemanagement.service.AssignmentService;
import com.dfedorino.coursemanagement.service.CourseService;
import com.dfedorino.coursemanagement.service.LessonService;
import com.dfedorino.coursemanagement.service.ModuleService;
import com.dfedorino.coursemanagement.service.SubmissionService;
import com.dfedorino.coursemanagement.service.UserService;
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
class SubmissionControllerTest {

    @Autowired
    MockMvc mockMvc;
    @Autowired
    ObjectMapper objectMapper;
    @Autowired
    UserService userService;
    @Autowired
    CourseService courseService;
    @Autowired
    ModuleService moduleService;
    @Autowired
    LessonService lessonService;
    @Autowired
    AssignmentService assignmentService;
    @Autowired
    SubmissionService submissionService;

    private AssignmentDto createAssignment(LocalDateTime dueDate, Integer maxScore) {
        CourseDto course = courseService.createCourse(
            new CreateCourseRequest("SC-C", null, null, null, null, null, null));
        ModuleDto module = moduleService.createModule(
            new CreateModuleRequest(course.id(), "M", 1, null));
        LessonDto lesson = lessonService.createLesson(
            new CreateLessonRequest(module.id(), "L", 1, null, null));
        return assignmentService.createAssignment(
            new CreateAssignmentRequest(lesson.id(), "HW", null, dueDate, maxScore));
    }

    private UserDto createStudent(String email) {
        return userService.createUser(new CreateUserRequest("S", email, Role.STUDENT));
    }

    private UserDto createTeacher(String email) {
        return userService.createUser(new CreateUserRequest("T", email, Role.TEACHER));
    }

    // ---------- submit ----------

    @Test
    void submit_returns201() throws Exception {
        AssignmentDto assignment = createAssignment(null, 100);
        UserDto student = createStudent("sc-s1@example.com");
        var body = new CreateSubmissionRequest(assignment.id(), student.id(), "my answer");

        mockMvc.perform(post("/api/submissions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
            .andExpect(status().isCreated())
            .andExpect(header().string("Location", containsString("/api/submissions/")))
            .andExpect(jsonPath("$.assignmentId").value(assignment.id()))
            .andExpect(jsonPath("$.studentId").value(student.id()))
            .andExpect(jsonPath("$.content").value("my answer"))
            .andExpect(jsonPath("$.submittedAt").exists())
            .andExpect(jsonPath("$.score").value(org.hamcrest.Matchers.nullValue()));
    }

    @Test
    void submit_missingFields_returns400() throws Exception {
        mockMvc.perform(post("/api/submissions")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value(containsString("assignmentId")));
    }

    @Test
    void submit_afterDeadline_returns409() throws Exception {
        AssignmentDto assignment = createAssignment(LocalDateTime.now().minusDays(1), null);
        UserDto student = createStudent("sc-s2@example.com");
        var body = new CreateSubmissionRequest(assignment.id(), student.id(), "x");

        mockMvc.perform(post("/api/submissions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.message").value(containsString("deadline")));
    }

    @Test
    void submit_nonStudent_returns409() throws Exception {
        AssignmentDto assignment = createAssignment(null, null);
        UserDto teacher = createTeacher("sc-t1@example.com");
        var body = new CreateSubmissionRequest(assignment.id(), teacher.id(), "x");

        mockMvc.perform(post("/api/submissions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.message").value(containsString("not a student")));
    }

    @Test
    void submit_missingAssignment_returns404() throws Exception {
        UserDto student = createStudent("sc-s3@example.com");
        var body = new CreateSubmissionRequest(999L, student.id(), "x");

        mockMvc.perform(post("/api/submissions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
            .andExpect(status().isNotFound());
    }

    @Test
    void submit_secondAttempt_returns409() throws Exception {
        AssignmentDto assignment = createAssignment(null, null);
        UserDto student = createStudent("sc-second@example.com");
        submissionService.submit(new CreateSubmissionRequest(assignment.id(), student.id(), "v1"));

        var body = new CreateSubmissionRequest(assignment.id(), student.id(), "v2");

        mockMvc.perform(post("/api/submissions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.message").value(containsString("already submitted")));
    }

    // ---------- find ----------

    @Test
    void findById_existing_returns200() throws Exception {
        AssignmentDto assignment = createAssignment(null, null);
        UserDto student = createStudent("sc-s4@example.com");
        SubmissionDto created = submissionService.submit(
            new CreateSubmissionRequest(assignment.id(), student.id(), "a"));

        mockMvc.perform(get("/api/submissions/{id}", created.id()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(created.id()));
    }

    @Test
    void findById_missing_returns404() throws Exception {
        mockMvc.perform(get("/api/submissions/{id}", 999L))
            .andExpect(status().isNotFound());
    }

    @Test
    void findByAssignment_returnsList() throws Exception {
        AssignmentDto assignment = createAssignment(null, null);
        UserDto s1 = createStudent("sc-s5@example.com");
        UserDto s2 = createStudent("sc-s6@example.com");
        submissionService.submit(new CreateSubmissionRequest(assignment.id(), s1.id(), "a"));
        submissionService.submit(new CreateSubmissionRequest(assignment.id(), s2.id(), "b"));

        mockMvc.perform(get("/api/submissions/by-assignment/{assignmentId}", assignment.id()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[*].studentId",
                containsInAnyOrder(s1.id().intValue(), s2.id().intValue())));
    }

    @Test
    void findByStudent_returnsList() throws Exception {
        AssignmentDto a1 = createAssignment(null, null);
        AssignmentDto a2 = createAssignment(null, null);
        UserDto student = createStudent("sc-s7@example.com");
        submissionService.submit(new CreateSubmissionRequest(a1.id(), student.id(), "a"));
        submissionService.submit(new CreateSubmissionRequest(a2.id(), student.id(), "b"));

        mockMvc.perform(get("/api/submissions/by-student/{studentId}", student.id()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(2));
    }

    // ---------- update content ----------

    @Test
    void updateContent_returns200() throws Exception {
        AssignmentDto assignment = createAssignment(null, 100);
        UserDto student = createStudent("sc-s8@example.com");
        SubmissionDto created = submissionService.submit(
            new CreateSubmissionRequest(assignment.id(), student.id(), "old"));

        mockMvc.perform(put("/api/submissions/{id}/content", created.id())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(
                    new UpdateSubmissionContentRequest("new"))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content").value("new"))
            .andExpect(jsonPath("$.score").value(org.hamcrest.Matchers.nullValue()));
    }

    @Test
    void updateContent_nullContent_returns400() throws Exception {
        AssignmentDto assignment = createAssignment(null, null);
        UserDto student = createStudent("sc-s9@example.com");
        SubmissionDto created = submissionService.submit(
            new CreateSubmissionRequest(assignment.id(), student.id(), "old"));

        mockMvc.perform(put("/api/submissions/{id}/content", created.id())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value(containsString("content")));
    }

    @Test
    void updateContent_missing_returns404() throws Exception {
        mockMvc.perform(put("/api/submissions/{id}/content", 999L)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"content\":\"x\"}"))
            .andExpect(status().isNotFound());
    }

    // ---------- grade ----------

    @Test
    void grade_returns200() throws Exception {
        AssignmentDto assignment = createAssignment(null, 100);
        UserDto student = createStudent("sc-s10@example.com");
        UserDto teacher = createTeacher("sc-t2@example.com");
        SubmissionDto created = submissionService.submit(
            new CreateSubmissionRequest(assignment.id(), student.id(), "a"));
        var body = new GradeSubmissionRequest(teacher.id(), 85, "Good");

        mockMvc.perform(post("/api/submissions/{id}/grade", created.id())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.score").value(85))
            .andExpect(jsonPath("$.feedback").value("Good"));
    }

    @Test
    void grade_exceedsMaxScore_returns409() throws Exception {
        AssignmentDto assignment = createAssignment(null, 100);
        UserDto student = createStudent("sc-s11@example.com");
        UserDto teacher = createTeacher("sc-t3@example.com");
        SubmissionDto created = submissionService.submit(
            new CreateSubmissionRequest(assignment.id(), student.id(), "a"));
        var body = new GradeSubmissionRequest(teacher.id(), 150, null);

        mockMvc.perform(post("/api/submissions/{id}/grade", created.id())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.message").value(containsString("max score")));
    }

    @Test
    void grade_negativeScore_returns400() throws Exception {
        AssignmentDto assignment = createAssignment(null, 100);
        UserDto student = createStudent("sc-s12@example.com");
        UserDto teacher = createTeacher("sc-t4@example.com");
        SubmissionDto created = submissionService.submit(
            new CreateSubmissionRequest(assignment.id(), student.id(), "a"));
        String body = "{\"graderId\":" + teacher.id() + ",\"score\":-1}";

        mockMvc.perform(post("/api/submissions/{id}/grade", created.id())
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isBadRequest());
    }

    @Test
    void grade_nonTeacher_returns409() throws Exception {
        AssignmentDto assignment = createAssignment(null, 100);
        UserDto student = createStudent("sc-s13@example.com");
        UserDto otherStudent = createStudent("sc-s14@example.com");
        SubmissionDto created = submissionService.submit(
            new CreateSubmissionRequest(assignment.id(), student.id(), "a"));
        var body = new GradeSubmissionRequest(otherStudent.id(), 50, null);

        mockMvc.perform(post("/api/submissions/{id}/grade", created.id())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.message").value(containsString("not a teacher")));
    }

    @Test
    void grade_missing_returns404() throws Exception {
        UserDto teacher = createTeacher("sc-t5@example.com");
        var body = new GradeSubmissionRequest(teacher.id(), 50, null);

        mockMvc.perform(post("/api/submissions/{id}/grade", 999L)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
            .andExpect(status().isNotFound());
    }
}