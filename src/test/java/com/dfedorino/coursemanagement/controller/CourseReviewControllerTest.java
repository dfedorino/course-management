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

import com.dfedorino.coursemanagement.domain.user.Role;
import com.dfedorino.coursemanagement.dto.course.CourseDto;
import com.dfedorino.coursemanagement.dto.course.CreateCourseRequest;
import com.dfedorino.coursemanagement.dto.review.CourseReviewDto;
import com.dfedorino.coursemanagement.dto.review.CreateCourseReviewRequest;
import com.dfedorino.coursemanagement.dto.review.UpdateCourseReviewRequest;
import com.dfedorino.coursemanagement.dto.user.CreateUserRequest;
import com.dfedorino.coursemanagement.dto.user.UserDto;
import com.dfedorino.coursemanagement.service.CourseReviewService;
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
class CourseReviewControllerTest {

    @Autowired
    MockMvc mockMvc;
    @Autowired
    ObjectMapper objectMapper;
    @Autowired
    CourseReviewService courseReviewService;
    @Autowired
    CourseService courseService;
    @Autowired
    UserService userService;
    @Autowired
    EnrollmentService enrollmentService;

    private UserDto createStudent(String email) {
        return userService.createUser(new CreateUserRequest("S", email, Role.STUDENT));
    }

    private UserDto createTeacher(String email) {
        return userService.createUser(new CreateUserRequest("T", email, Role.TEACHER));
    }

    private CourseDto createCourse(String title) {
        return courseService.createCourse(
            new CreateCourseRequest(title, null, null, null, null, null, null));
    }

    // ---------- create ----------

    @Test
    void create_returns201() throws Exception {
        UserDto student = createStudent("rc-s1@example.com");
        CourseDto course = createCourse("RC-C1");
        enrollmentService.enrollStudent(student.id(), course.id());
        var body = new CreateCourseReviewRequest(course.id(), student.id(), 5, "Great");

        mockMvc.perform(post("/api/reviews")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
            .andExpect(status().isCreated())
            .andExpect(header().string("Location", containsString("/api/reviews/")))
            .andExpect(jsonPath("$.courseId").value(course.id()))
            .andExpect(jsonPath("$.studentId").value(student.id()))
            .andExpect(jsonPath("$.rating").value(5))
            .andExpect(jsonPath("$.comment").value("Great"))
            .andExpect(jsonPath("$.createdAt").exists());
    }

    @Test
    void create_missingFields_returns400() throws Exception {
        mockMvc.perform(post("/api/reviews")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value(containsString("courseId")));
    }

    @Test
    void create_ratingBelowMin_returns400() throws Exception {
        UserDto student = createStudent("rc-s2@example.com");
        CourseDto course = createCourse("RC-C2");
        enrollmentService.enrollStudent(student.id(), course.id());
        var body = new CreateCourseReviewRequest(course.id(), student.id(), 0, null);

        mockMvc.perform(post("/api/reviews")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value(containsString("rating")));
    }

    @Test
    void create_ratingAboveMax_returns400() throws Exception {
        UserDto student = createStudent("rc-s3@example.com");
        CourseDto course = createCourse("RC-C3");
        enrollmentService.enrollStudent(student.id(), course.id());
        var body = new CreateCourseReviewRequest(course.id(), student.id(), 6, null);

        mockMvc.perform(post("/api/reviews")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
            .andExpect(status().isBadRequest());
    }

    @Test
    void create_notEnrolled_returns409() throws Exception {
        UserDto student = createStudent("rc-s4@example.com");
        CourseDto course = createCourse("RC-C4");
        var body = new CreateCourseReviewRequest(course.id(), student.id(), 5, null);

        mockMvc.perform(post("/api/reviews")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.message").value(containsString("not enrolled")));
    }

    @Test
    void create_alreadyReviewed_returns409() throws Exception {
        UserDto student = createStudent("rc-s5@example.com");
        CourseDto course = createCourse("RC-C5");
        enrollmentService.enrollStudent(student.id(), course.id());
        courseReviewService.createReview(
            new CreateCourseReviewRequest(course.id(), student.id(), 5, null));
        var body = new CreateCourseReviewRequest(course.id(), student.id(), 4, null);

        mockMvc.perform(post("/api/reviews")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.message").value(containsString("already reviewed")));
    }

    @Test
    void create_nonStudent_returns409() throws Exception {
        UserDto teacher = createTeacher("rc-t1@example.com");
        CourseDto course = createCourse("RC-C6");
        var body = new CreateCourseReviewRequest(course.id(), teacher.id(), 5, null);

        mockMvc.perform(post("/api/reviews")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.message").value(containsString("not a student")));
    }

    @Test
    void create_missingCourse_returns404() throws Exception {
        UserDto student = createStudent("rc-s6@example.com");
        var body = new CreateCourseReviewRequest(999L, student.id(), 5, null);

        mockMvc.perform(post("/api/reviews")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
            .andExpect(status().isNotFound());
    }

    // ---------- find ----------

    @Test
    void findById_existing_returns200() throws Exception {
        UserDto student = createStudent("rc-s7@example.com");
        CourseDto course = createCourse("RC-C7");
        enrollmentService.enrollStudent(student.id(), course.id());
        CourseReviewDto created = courseReviewService.createReview(
            new CreateCourseReviewRequest(course.id(), student.id(), 5, null));

        mockMvc.perform(get("/api/reviews/{id}", created.id()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(created.id()));
    }

    @Test
    void findById_missing_returns404() throws Exception {
        mockMvc.perform(get("/api/reviews/{id}", 999L))
            .andExpect(status().isNotFound());
    }

    @Test
    void findByCourse_returnsList() throws Exception {
        UserDto s1 = createStudent("rc-s8@example.com");
        UserDto s2 = createStudent("rc-s9@example.com");
        CourseDto course = createCourse("RC-C8");
        enrollmentService.enrollStudent(s1.id(), course.id());
        enrollmentService.enrollStudent(s2.id(), course.id());
        courseReviewService.createReview(
            new CreateCourseReviewRequest(course.id(), s1.id(), 5, "Good"));
        courseReviewService.createReview(
            new CreateCourseReviewRequest(course.id(), s2.id(), 4, "Ok"));

        mockMvc.perform(get("/api/reviews/by-course/{courseId}", course.id()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[*].studentId",
                containsInAnyOrder(s1.id().intValue(), s2.id().intValue())));
    }

    @Test
    void findByStudent_returnsList() throws Exception {
        UserDto student = createStudent("rc-s10@example.com");
        CourseDto c1 = createCourse("RC-C9");
        CourseDto c2 = createCourse("RC-C10");
        enrollmentService.enrollStudent(student.id(), c1.id());
        enrollmentService.enrollStudent(student.id(), c2.id());
        courseReviewService.createReview(
            new CreateCourseReviewRequest(c1.id(), student.id(), 5, null));
        courseReviewService.createReview(
            new CreateCourseReviewRequest(c2.id(), student.id(), 4, null));

        mockMvc.perform(get("/api/reviews/by-student/{studentId}", student.id()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(2));
    }

    // ---------- update ----------

    @Test
    void update_returns200() throws Exception {
        UserDto student = createStudent("rc-s11@example.com");
        CourseDto course = createCourse("RC-C11");
        enrollmentService.enrollStudent(student.id(), course.id());
        CourseReviewDto created = courseReviewService.createReview(
            new CreateCourseReviewRequest(course.id(), student.id(), 3, "old"));

        mockMvc.perform(put("/api/reviews/{id}", created.id())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(
                    new UpdateCourseReviewRequest(5, null))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.rating").value(5))
            .andExpect(jsonPath("$.comment").value("old"));
    }

    @Test
    void update_outOfRange_returns400() throws Exception {
        UserDto student = createStudent("rc-s12@example.com");
        CourseDto course = createCourse("RC-C12");
        enrollmentService.enrollStudent(student.id(), course.id());
        CourseReviewDto created = courseReviewService.createReview(
            new CreateCourseReviewRequest(course.id(), student.id(), 3, null));

        mockMvc.perform(put("/api/reviews/{id}", created.id())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"rating\":10}"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void update_missing_returns404() throws Exception {
        mockMvc.perform(put("/api/reviews/{id}", 999L)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"rating\":5}"))
            .andExpect(status().isNotFound());
    }

    // ---------- delete ----------

    @Test
    void delete_returns204() throws Exception {
        UserDto student = createStudent("rc-s13@example.com");
        CourseDto course = createCourse("RC-C13");
        enrollmentService.enrollStudent(student.id(), course.id());
        CourseReviewDto created = courseReviewService.createReview(
            new CreateCourseReviewRequest(course.id(), student.id(), 5, null));

        mockMvc.perform(delete("/api/reviews/{id}", created.id()))
            .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/reviews/{id}", created.id()))
            .andExpect(status().isNotFound());
    }

    @Test
    void delete_missing_returns404() throws Exception {
        mockMvc.perform(delete("/api/reviews/{id}", 999L))
            .andExpect(status().isNotFound());
    }
}