package com.dfedorino.coursemanagement.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.dfedorino.coursemanagement.domain.course.EnrollmentStatus;
import com.dfedorino.coursemanagement.domain.user.Role;
import com.dfedorino.coursemanagement.dto.course.CourseDto;
import com.dfedorino.coursemanagement.dto.course.CreateCourseRequest;
import com.dfedorino.coursemanagement.dto.enrollment.EnrollmentDto;
import com.dfedorino.coursemanagement.dto.user.CreateUserRequest;
import com.dfedorino.coursemanagement.dto.user.UserDto;
import com.dfedorino.coursemanagement.repository.exception.NotFoundException;
import com.dfedorino.coursemanagement.service.exception.BusinessRuleException;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class EnrollmentServiceTest {

    @Autowired
    EnrollmentService enrollmentService;
    @Autowired
    UserService userService;
    @Autowired
    CourseService courseService;

    private UserDto createStudent(String email) {
        return userService.createUser(new CreateUserRequest("Student", email, Role.STUDENT));
    }

    private CourseDto createCourse(String title) {
        return courseService.createCourse(
            new CreateCourseRequest(title, null, null, null, null, null, null));
    }

    // ---------- enrollStudent ----------

    @Test
    void enrollStudent_savesActiveEnrollment() {
        UserDto student = createStudent("s1@example.com");
        CourseDto course = createCourse("C1");

        EnrollmentDto dto = enrollmentService.enrollStudent(student.id(), course.id());

        assertThat(dto.id()).isNotNull();
        assertThat(dto.studentId()).isEqualTo(student.id());
        assertThat(dto.studentName()).isEqualTo("Student");
        assertThat(dto.courseId()).isEqualTo(course.id());
        assertThat(dto.courseTitle()).isEqualTo("C1");
        assertThat(dto.status()).isEqualTo(EnrollmentStatus.ACTIVE);
        assertThat(dto.enrollDate()).isNotNull();
    }

    @Test
    void enrollStudent_missingStudent_throws() {
        CourseDto course = createCourse("C1");

        assertThatThrownBy(() -> enrollmentService.enrollStudent(999L, course.id()))
            .isInstanceOf(NotFoundException.class);
    }

    @Test
    void enrollStudent_deletedStudent_throws() {
        UserDto student = createStudent("s-del@example.com");
        userService.deleteUser(student.id());
        CourseDto course = createCourse("C1");

        assertThatThrownBy(() -> enrollmentService.enrollStudent(student.id(), course.id()))
            .isInstanceOf(NotFoundException.class);
    }

    @Test
    void enrollStudent_nonStudentRole_throws() {
        UserDto teacher = userService.createUser(
            new CreateUserRequest("T", "t-role@example.com", Role.TEACHER));
        CourseDto course = createCourse("C1");

        assertThatThrownBy(() -> enrollmentService.enrollStudent(teacher.id(), course.id()))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessageContaining("not a student");
    }

    @Test
    void enrollStudent_missingCourse_throws() {
        UserDto student = createStudent("s2@example.com");

        assertThatThrownBy(() -> enrollmentService.enrollStudent(student.id(), 999L))
            .isInstanceOf(NotFoundException.class);
    }

    @Test
    void enrollStudent_alreadyEnrolled_throws() {
        UserDto student = createStudent("s3@example.com");
        CourseDto course = createCourse("C1");
        enrollmentService.enrollStudent(student.id(), course.id());

        assertThatThrownBy(() -> enrollmentService.enrollStudent(student.id(), course.id()))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessageContaining("already enrolled");
    }

    @Test
    void enrollStudent_afterCancelled_stillThrows() {
        UserDto student = createStudent("s4@example.com");
        CourseDto course = createCourse("C1");
        EnrollmentDto dto = enrollmentService.enrollStudent(student.id(), course.id());
        enrollmentService.cancelEnrollment(dto.id());

        assertThatThrownBy(() -> enrollmentService.enrollStudent(student.id(), course.id()))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessageContaining("already enrolled");
    }

    // ---------- find ----------

    @Test
    void findEnrollmentById_missing_returnsEmpty() {
        assertThat(enrollmentService.findEnrollmentById(999L)).isEmpty();
    }

    @Test
    void findEnrollmentById_existing_returnsEnrollment() {
        UserDto student = createStudent("s5@example.com");
        CourseDto course = createCourse("C1");
        EnrollmentDto created = enrollmentService.enrollStudent(student.id(), course.id());

        assertThat(enrollmentService.findEnrollmentById(created.id()))
            .isPresent()
            .get()
            .extracting(EnrollmentDto::studentId)
            .isEqualTo(student.id());
    }

    @Test
    void findEnrollmentsByStudentId_returnsList() {
        UserDto student = createStudent("s6@example.com");
        CourseDto c1 = createCourse("C1");
        CourseDto c2 = createCourse("C2");
        enrollmentService.enrollStudent(student.id(), c1.id());
        enrollmentService.enrollStudent(student.id(), c2.id());

        List<EnrollmentDto> list = enrollmentService.findEnrollmentsByStudentId(student.id());

        assertThat(list).hasSize(2);
        assertThat(list).extracting(EnrollmentDto::courseId)
            .containsExactlyInAnyOrder(c1.id(), c2.id());
    }

    @Test
    void findEnrollmentsByStudentId_noneFound_returnsEmpty() {
        UserDto student = createStudent("s7@example.com");

        assertThat(enrollmentService.findEnrollmentsByStudentId(student.id())).isEmpty();
    }

    @Test
    void findEnrollmentsByCourseId_returnsList() {
        UserDto s1 = createStudent("s8@example.com");
        UserDto s2 = createStudent("s9@example.com");
        CourseDto course = createCourse("C1");
        enrollmentService.enrollStudent(s1.id(), course.id());
        enrollmentService.enrollStudent(s2.id(), course.id());

        List<EnrollmentDto> list = enrollmentService.findEnrollmentsByCourseId(course.id());

        assertThat(list).hasSize(2);
        assertThat(list).extracting(EnrollmentDto::studentId)
            .containsExactlyInAnyOrder(s1.id(), s2.id());
    }

    // ---------- complete ----------

    @Test
    void completeEnrollment_setsCompleted() {
        UserDto student = createStudent("s10@example.com");
        CourseDto course = createCourse("C1");
        EnrollmentDto created = enrollmentService.enrollStudent(student.id(), course.id());

        EnrollmentDto completed = enrollmentService.completeEnrollment(created.id());

        assertThat(completed.status()).isEqualTo(EnrollmentStatus.COMPLETED);
    }

    @Test
    void completeEnrollment_alreadyCompleted_throws() {
        UserDto student = createStudent("s11@example.com");
        CourseDto course = createCourse("C1");
        EnrollmentDto created = enrollmentService.enrollStudent(student.id(), course.id());
        enrollmentService.completeEnrollment(created.id());

        assertThatThrownBy(() -> enrollmentService.completeEnrollment(created.id()))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessageContaining("Only ACTIVE");
    }

    @Test
    void completeEnrollment_cancelled_throws() {
        UserDto student = createStudent("s12@example.com");
        CourseDto course = createCourse("C1");
        EnrollmentDto created = enrollmentService.enrollStudent(student.id(), course.id());
        enrollmentService.cancelEnrollment(created.id());

        assertThatThrownBy(() -> enrollmentService.completeEnrollment(created.id()))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessageContaining("Only ACTIVE");
    }

    @Test
    void completeEnrollment_missing_throws() {
        assertThatThrownBy(() -> enrollmentService.completeEnrollment(999L))
            .isInstanceOf(NotFoundException.class);
    }

    // ---------- cancel ----------

    @Test
    void cancelEnrollment_setsCancelled() {
        UserDto student = createStudent("s13@example.com");
        CourseDto course = createCourse("C1");
        EnrollmentDto created = enrollmentService.enrollStudent(student.id(), course.id());

        EnrollmentDto cancelled = enrollmentService.cancelEnrollment(created.id());

        assertThat(cancelled.status()).isEqualTo(EnrollmentStatus.CANCELLED);
    }

    @Test
    void cancelEnrollment_completed_setsCancelled() {
        UserDto student = createStudent("s14@example.com");
        CourseDto course = createCourse("C1");
        EnrollmentDto created = enrollmentService.enrollStudent(student.id(), course.id());
        enrollmentService.completeEnrollment(created.id());

        EnrollmentDto cancelled = enrollmentService.cancelEnrollment(created.id());

        assertThat(cancelled.status()).isEqualTo(EnrollmentStatus.CANCELLED);
    }

    @Test
    void cancelEnrollment_alreadyCancelled_throws() {
        UserDto student = createStudent("s15@example.com");
        CourseDto course = createCourse("C1");
        EnrollmentDto created = enrollmentService.enrollStudent(student.id(), course.id());
        enrollmentService.cancelEnrollment(created.id());

        assertThatThrownBy(() -> enrollmentService.cancelEnrollment(created.id()))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessageContaining("already cancelled");
    }

    @Test
    void cancelEnrollment_missing_throws() {
        assertThatThrownBy(() -> enrollmentService.cancelEnrollment(999L))
            .isInstanceOf(NotFoundException.class);
    }
}