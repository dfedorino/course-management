package com.dfedorino.coursemanagement.controller;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.dfedorino.coursemanagement.domain.user.Role;
import com.dfedorino.coursemanagement.dto.course.CourseDto;
import com.dfedorino.coursemanagement.dto.course.CreateCourseRequest;
import com.dfedorino.coursemanagement.dto.enrollment.CreateEnrollmentRequest;
import com.dfedorino.coursemanagement.dto.enrollment.EnrollmentDto;
import com.dfedorino.coursemanagement.dto.user.CreateUserRequest;
import com.dfedorino.coursemanagement.dto.user.UserDto;
import com.dfedorino.coursemanagement.service.CourseService;
import com.dfedorino.coursemanagement.service.EnrollmentService;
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
class EnrollmentControllerTest {

    @Autowired
    MockMvc mockMvc;
    @Autowired
    ObjectMapper objectMapper;
    @Autowired
    UserService userService;
    @Autowired
    CourseService courseService;
    @Autowired
    EnrollmentService enrollmentService;

    private UserDto createStudent(String email) {
        return userService.createUser(new CreateUserRequest("S", email, Role.STUDENT));
    }

    private CourseDto createCourse(String title) {
        return courseService.createCourse(
            new CreateCourseRequest(title, null, null, null, null, null, null));
    }

    // ---------- enroll ----------

    @Test
    void enroll_returns201() throws Exception {
        UserDto student = createStudent("ec-s1@example.com");
        CourseDto course = createCourse("EC-C1");

        mockMvc.perform(post("/api/enrollments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(
                    new CreateEnrollmentRequest(student.id(), course.id()))))
            .andExpect(status().isCreated())
            .andExpect(header().string("Location", containsString("/api/enrollments/")))
            .andExpect(jsonPath("$.studentId").value(student.id()))
            .andExpect(jsonPath("$.courseId").value(course.id()))
            .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    void enroll_missingFields_returns400() throws Exception {
        mockMvc.perform(post("/api/enrollments")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value(containsString("studentId")));
    }

    @Test
    void enroll_alreadyEnrolled_returns409() throws Exception {
        UserDto student = createStudent("ec-s2@example.com");
        CourseDto course = createCourse("EC-C2");
        enrollmentService.enrollStudent(student.id(), course.id());

        mockMvc.perform(post("/api/enrollments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(
                    new CreateEnrollmentRequest(student.id(), course.id()))))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.message").value(containsString("already enrolled")));
    }

    @Test
    void enroll_nonStudent_returns409() throws Exception {
        UserDto teacher = userService.createUser(
            new CreateUserRequest("T", "ec-teacher@example.com", Role.TEACHER));
        CourseDto course = createCourse("EC-C3");

        mockMvc.perform(post("/api/enrollments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(
                    new CreateEnrollmentRequest(teacher.id(), course.id()))))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.message").value(containsString("not a student")));
    }

    @Test
    void enroll_missingStudent_returns404() throws Exception {
        CourseDto course = createCourse("EC-C4");

        mockMvc.perform(post("/api/enrollments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(
                    new CreateEnrollmentRequest(999L, course.id()))))
            .andExpect(status().isNotFound());
    }

    // ---------- find ----------

    @Test
    void findById_existing_returns200() throws Exception {
        UserDto student = createStudent("ec-s3@example.com");
        CourseDto course = createCourse("EC-C5");
        EnrollmentDto enrollment = enrollmentService.enrollStudent(student.id(), course.id());

        mockMvc.perform(get("/api/enrollments/{id}", enrollment.id()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(enrollment.id()));
    }

    @Test
    void findById_missing_returns404() throws Exception {
        mockMvc.perform(get("/api/enrollments/{id}", 999L))
            .andExpect(status().isNotFound());
    }

    @Test
    void findByStudent_returnsList() throws Exception {
        UserDto student = createStudent("ec-s4@example.com");
        CourseDto c1 = createCourse("EC-C6");
        CourseDto c2 = createCourse("EC-C7");
        enrollmentService.enrollStudent(student.id(), c1.id());
        enrollmentService.enrollStudent(student.id(), c2.id());

        mockMvc.perform(get("/api/enrollments/by-student/{studentId}", student.id()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[*].courseId",
                containsInAnyOrder(c1.id().intValue(), c2.id().intValue())));
    }

    @Test
    void findByCourse_returnsList() throws Exception {
        UserDto s1 = createStudent("ec-s5@example.com");
        UserDto s2 = createStudent("ec-s6@example.com");
        CourseDto course = createCourse("EC-C8");
        enrollmentService.enrollStudent(s1.id(), course.id());
        enrollmentService.enrollStudent(s2.id(), course.id());

        mockMvc.perform(get("/api/enrollments/by-course/{courseId}", course.id()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(2));
    }

    // ---------- complete / cancel ----------

    @Test
    void complete_returns200() throws Exception {
        UserDto student = createStudent("ec-s7@example.com");
        CourseDto course = createCourse("EC-C9");
        EnrollmentDto enrollment = enrollmentService.enrollStudent(student.id(), course.id());

        mockMvc.perform(post("/api/enrollments/{id}/complete", enrollment.id()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("COMPLETED"));
    }

    @Test
    void complete_alreadyCompleted_returns409() throws Exception {
        UserDto student = createStudent("ec-s8@example.com");
        CourseDto course = createCourse("EC-C10");
        EnrollmentDto enrollment = enrollmentService.enrollStudent(student.id(), course.id());
        enrollmentService.completeEnrollment(enrollment.id());

        mockMvc.perform(post("/api/enrollments/{id}/complete", enrollment.id()))
            .andExpect(status().isConflict());
    }

    @Test
    void cancel_returns200() throws Exception {
        UserDto student = createStudent("ec-s9@example.com");
        CourseDto course = createCourse("EC-C11");
        EnrollmentDto enrollment = enrollmentService.enrollStudent(student.id(), course.id());

        mockMvc.perform(post("/api/enrollments/{id}/cancel", enrollment.id()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("CANCELLED"));
    }

    @Test
    void complete_missing_returns404() throws Exception {
        mockMvc.perform(post("/api/enrollments/{id}/complete", 999L))
            .andExpect(status().isNotFound());
    }
}