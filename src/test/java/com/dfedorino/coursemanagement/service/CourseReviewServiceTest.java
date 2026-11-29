package com.dfedorino.coursemanagement.service;

import com.dfedorino.coursemanagement.domain.user.Role;
import com.dfedorino.coursemanagement.dto.course.CourseDto;
import com.dfedorino.coursemanagement.dto.course.CreateCourseRequest;
import com.dfedorino.coursemanagement.dto.review.CourseReviewDto;
import com.dfedorino.coursemanagement.dto.review.CreateCourseReviewRequest;
import com.dfedorino.coursemanagement.dto.review.UpdateCourseReviewRequest;
import com.dfedorino.coursemanagement.dto.user.CreateUserRequest;
import com.dfedorino.coursemanagement.dto.user.UserDto;
import com.dfedorino.coursemanagement.service.exception.BusinessRuleException;
import com.dfedorino.coursemanagement.repository.exception.NotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class CourseReviewServiceTest {

    @Autowired CourseReviewService courseReviewService;
    @Autowired CourseService courseService;
    @Autowired UserService userService;
    @Autowired EnrollmentService enrollmentService;

    private CourseDto createCourse(String title) {
        return courseService.createCourse(
            new CreateCourseRequest(title, null, null, null, null, null, null));
    }

    private UserDto createStudent(String email) {
        return userService.createUser(new CreateUserRequest("S", email, Role.STUDENT));
    }

    private UserDto createTeacher(String email) {
        return userService.createUser(new CreateUserRequest("T", email, Role.TEACHER));
    }

    // ---------- create ----------

    @Test
    void createReview_savesReview() {
        UserDto student = createStudent("r1@example.com");
        CourseDto course = createCourse("C1");
        enrollmentService.enrollStudent(student.id(), course.id());

        CourseReviewDto dto = courseReviewService.createReview(
            new CreateCourseReviewRequest(course.id(), student.id(), 5, "Great"));

        assertThat(dto.id()).isNotNull();
        assertThat(dto.courseId()).isEqualTo(course.id());
        assertThat(dto.courseTitle()).isEqualTo("C1");
        assertThat(dto.studentId()).isEqualTo(student.id());
        assertThat(dto.studentName()).isEqualTo("S");
        assertThat(dto.rating()).isEqualTo(5);
        assertThat(dto.comment()).isEqualTo("Great");
        assertThat(dto.createdAt()).isNotNull();
    }

    @Test
    void createReview_missingStudent_throws() {
        CourseDto course = createCourse("C1");

        assertThatThrownBy(() -> courseReviewService.createReview(
            new CreateCourseReviewRequest(course.id(), 999L, 5, null)))
            .isInstanceOf(NotFoundException.class);
    }

    @Test
    void createReview_deletedStudent_throws() {
        UserDto student = createStudent("r-del@example.com");
        CourseDto course = createCourse("C1");
        enrollmentService.enrollStudent(student.id(), course.id());
        userService.deleteUser(student.id());

        assertThatThrownBy(() -> courseReviewService.createReview(
            new CreateCourseReviewRequest(course.id(), student.id(), 5, null)))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessageContaining("deleted");
    }

    @Test
    void createReview_nonStudentRole_throws() {
        UserDto teacher = createTeacher("r-teacher@example.com");
        CourseDto course = createCourse("C1");

        assertThatThrownBy(() -> courseReviewService.createReview(
            new CreateCourseReviewRequest(course.id(), teacher.id(), 5, null)))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessageContaining("not a student");
    }

    @Test
    void createReview_missingCourse_throws() {
        UserDto student = createStudent("r2@example.com");

        assertThatThrownBy(() -> courseReviewService.createReview(
            new CreateCourseReviewRequest(999L, student.id(), 5, null)))
            .isInstanceOf(NotFoundException.class);
    }

    @Test
    void createReview_notEnrolled_throws() {
        UserDto student = createStudent("r3@example.com");
        CourseDto course = createCourse("C1");

        assertThatThrownBy(() -> courseReviewService.createReview(
            new CreateCourseReviewRequest(course.id(), student.id(), 5, null)))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessageContaining("not enrolled");
    }

    @Test
    void createReview_alreadyReviewed_throws() {
        UserDto student = createStudent("r4@example.com");
        CourseDto course = createCourse("C1");
        enrollmentService.enrollStudent(student.id(), course.id());
        courseReviewService.createReview(
            new CreateCourseReviewRequest(course.id(), student.id(), 5, null));

        assertThatThrownBy(() -> courseReviewService.createReview(
            new CreateCourseReviewRequest(course.id(), student.id(), 4, null)))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessageContaining("already reviewed");
    }

    @Test
    void createReview_ratingBelowOne_throws() {
        UserDto student = createStudent("r5@example.com");
        CourseDto course = createCourse("C1");
        enrollmentService.enrollStudent(student.id(), course.id());

        assertThatThrownBy(() -> courseReviewService.createReview(
            new CreateCourseReviewRequest(course.id(), student.id(), 0, null)))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessageContaining("between 1 and 5");
    }

    @Test
    void createReview_ratingAboveFive_throws() {
        UserDto student = createStudent("r6@example.com");
        CourseDto course = createCourse("C1");
        enrollmentService.enrollStudent(student.id(), course.id());

        assertThatThrownBy(() -> courseReviewService.createReview(
            new CreateCourseReviewRequest(course.id(), student.id(), 6, null)))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessageContaining("between 1 and 5");
    }

    @Test
    void createReview_nullRating_throws() {
        UserDto student = createStudent("r7@example.com");
        CourseDto course = createCourse("C1");
        enrollmentService.enrollStudent(student.id(), course.id());

        assertThatThrownBy(() -> courseReviewService.createReview(
            new CreateCourseReviewRequest(course.id(), student.id(), null, null)))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessageContaining("must not be null");
    }

    // ---------- find ----------

    @Test
    void findReviewById_missing_returnsEmpty() {
        assertThat(courseReviewService.findReviewById(999L)).isEmpty();
    }

    @Test
    void findReviewsByCourseId_returnsList() {
        UserDto s1 = createStudent("r8@example.com");
        UserDto s2 = createStudent("r9@example.com");
        CourseDto course = createCourse("C1");
        enrollmentService.enrollStudent(s1.id(), course.id());
        enrollmentService.enrollStudent(s2.id(), course.id());
        courseReviewService.createReview(new CreateCourseReviewRequest(course.id(), s1.id(), 5, "good"));
        courseReviewService.createReview(new CreateCourseReviewRequest(course.id(), s2.id(), 4, "ok"));

        List<CourseReviewDto> list = courseReviewService.findReviewsByCourseId(course.id());

        assertThat(list).hasSize(2);
        assertThat(list).extracting(CourseReviewDto::studentId)
            .containsExactlyInAnyOrder(s1.id(), s2.id());
    }

    @Test
    void findReviewsByCourseId_deletedStudent_excluded() {
        UserDto s1 = createStudent("r10@example.com");
        UserDto s2 = createStudent("r11@example.com");
        CourseDto course = createCourse("C1");
        enrollmentService.enrollStudent(s1.id(), course.id());
        enrollmentService.enrollStudent(s2.id(), course.id());
        courseReviewService.createReview(new CreateCourseReviewRequest(course.id(), s1.id(), 5, null));
        courseReviewService.createReview(new CreateCourseReviewRequest(course.id(), s2.id(), 4, null));
        userService.deleteUser(s2.id());

        assertThat(courseReviewService.findReviewsByCourseId(course.id()))
            .extracting(CourseReviewDto::studentId)
            .containsExactly(s1.id());
    }

    @Test
    void findReviewsByStudentId_returnsList() {
        UserDto student = createStudent("r12@example.com");
        CourseDto c1 = createCourse("C1");
        CourseDto c2 = createCourse("C2");
        enrollmentService.enrollStudent(student.id(), c1.id());
        enrollmentService.enrollStudent(student.id(), c2.id());
        courseReviewService.createReview(new CreateCourseReviewRequest(c1.id(), student.id(), 5, null));
        courseReviewService.createReview(new CreateCourseReviewRequest(c2.id(), student.id(), 4, null));

        assertThat(courseReviewService.findReviewsByStudentId(student.id())).hasSize(2);
    }

    @Test
    void findReviewsByStudentId_deletedStudent_returnsEmpty() {
        UserDto student = createStudent("r13@example.com");
        CourseDto course = createCourse("C1");
        enrollmentService.enrollStudent(student.id(), course.id());
        courseReviewService.createReview(new CreateCourseReviewRequest(course.id(), student.id(), 5, null));
        userService.deleteUser(student.id());

        assertThat(courseReviewService.findReviewsByStudentId(student.id())).isEmpty();
    }

    // ---------- update ----------

    @Test
    void updateReview_changesFields() {
        UserDto student = createStudent("r14@example.com");
        CourseDto course = createCourse("C1");
        enrollmentService.enrollStudent(student.id(), course.id());
        CourseReviewDto created = courseReviewService.createReview(
            new CreateCourseReviewRequest(course.id(), student.id(), 3, "old"));

        CourseReviewDto updated = courseReviewService.updateReview(created.id(),
            new UpdateCourseReviewRequest(5, null));

        assertThat(updated.rating()).isEqualTo(5);
        assertThat(updated.comment()).isEqualTo("old"); // null → не тронут
    }

    @Test
    void updateReview_newRatingOutOfRange_throws() {
        UserDto student = createStudent("r15@example.com");
        CourseDto course = createCourse("C1");
        enrollmentService.enrollStudent(student.id(), course.id());
        CourseReviewDto created = courseReviewService.createReview(
            new CreateCourseReviewRequest(course.id(), student.id(), 3, null));

        assertThatThrownBy(() -> courseReviewService.updateReview(created.id(),
            new UpdateCourseReviewRequest(10, null)))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessageContaining("between 1 and 5");
    }

    @Test
    void updateReview_missing_throws() {
        assertThatThrownBy(() -> courseReviewService.updateReview(999L,
            new UpdateCourseReviewRequest(5, null)))
            .isInstanceOf(NotFoundException.class);
    }

    // ---------- delete ----------

    @Test
    void deleteReview_removesReview() {
        UserDto student = createStudent("r16@example.com");
        CourseDto course = createCourse("C1");
        enrollmentService.enrollStudent(student.id(), course.id());
        CourseReviewDto created = courseReviewService.createReview(
            new CreateCourseReviewRequest(course.id(), student.id(), 5, null));

        courseReviewService.deleteReview(created.id());

        assertThat(courseReviewService.findReviewById(created.id())).isEmpty();
    }

    @Test
    void deleteReview_missing_throws() {
        assertThatThrownBy(() -> courseReviewService.deleteReview(999L))
            .isInstanceOf(NotFoundException.class);
    }
}