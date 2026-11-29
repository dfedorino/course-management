package com.dfedorino.coursemanagement.service;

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
import com.dfedorino.coursemanagement.service.exception.BusinessRuleException;
import com.dfedorino.coursemanagement.repository.exception.NotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class SubmissionServiceTest {

    @Autowired SubmissionService submissionService;
    @Autowired AssignmentService assignmentService;
    @Autowired LessonService lessonService;
    @Autowired ModuleService moduleService;
    @Autowired CourseService courseService;
    @Autowired UserService userService;

    private AssignmentDto createAssignment(LocalDateTime dueDate, Integer maxScore) {
        CourseDto course = courseService.createCourse(
            new CreateCourseRequest("C", null, null, null, null, null, null));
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
    void submit_savesSubmission() {
        AssignmentDto assignment = createAssignment(null, 100);
        UserDto student = createStudent("s1@example.com");

        SubmissionDto dto = submissionService.submit(
            new CreateSubmissionRequest(assignment.id(), student.id(), "my answer"));

        assertThat(dto.id()).isNotNull();
        assertThat(dto.assignmentId()).isEqualTo(assignment.id());
        assertThat(dto.studentId()).isEqualTo(student.id());
        assertThat(dto.studentName()).isEqualTo("S");
        assertThat(dto.content()).isEqualTo("my answer");
        assertThat(dto.submittedAt()).isNotNull();
        assertThat(dto.score()).isNull();
        assertThat(dto.feedback()).isNull();
        assertThat(submissionService.findSubmissionById(dto.id())).isPresent();
    }

    @Test
    void submit_missingAssignment_throws() {
        UserDto student = createStudent("s2@example.com");

        assertThatThrownBy(() -> submissionService.submit(
            new CreateSubmissionRequest(999L, student.id(), "x")))
            .isInstanceOf(NotFoundException.class);
    }

    @Test
    void submit_missingStudent_throws() {
        AssignmentDto assignment = createAssignment(null, null);

        assertThatThrownBy(() -> submissionService.submit(
            new CreateSubmissionRequest(assignment.id(), 999L, "x")))
            .isInstanceOf(NotFoundException.class);
    }

    @Test
    void submit_deletedStudent_throws() {
        AssignmentDto assignment = createAssignment(null, null);
        UserDto student = createStudent("s-del@example.com");
        userService.deleteUser(student.id());

        assertThatThrownBy(() -> submissionService.submit(
            new CreateSubmissionRequest(assignment.id(), student.id(), "x")))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessageContaining("deleted");
    }

    @Test
    void submit_nonStudentRole_throws() {
        AssignmentDto assignment = createAssignment(null, null);
        UserDto teacher = createTeacher("t1@example.com");

        assertThatThrownBy(() -> submissionService.submit(
            new CreateSubmissionRequest(assignment.id(), teacher.id(), "x")))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessageContaining("not a student");
    }

    @Test
    void submit_afterDeadline_throws() {
        AssignmentDto assignment = createAssignment(LocalDateTime.now().minusDays(1), null);
        UserDto student = createStudent("s3@example.com");

        assertThatThrownBy(() -> submissionService.submit(
            new CreateSubmissionRequest(assignment.id(), student.id(), "x")))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessageContaining("deadline");
    }

    @Test
    void submit_secondAttempt_throws() {
        AssignmentDto assignment = createAssignment(null, null);
        UserDto student = createStudent("s-second@example.com");
        submissionService.submit(new CreateSubmissionRequest(assignment.id(), student.id(), "v1"));

        assertThatThrownBy(() -> submissionService.submit(
            new CreateSubmissionRequest(assignment.id(), student.id(), "v2")))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessageContaining("already submitted");
    }

    // ---------- find ----------

    @Test
    void findSubmissionById_missing_returnsEmpty() {
        assertThat(submissionService.findSubmissionById(999L)).isEmpty();
    }

    @Test
    void findSubmissionsByAssignmentId_returnsList() {
        AssignmentDto assignment = createAssignment(null, null);
        UserDto s1 = createStudent("s5@example.com");
        UserDto s2 = createStudent("s6@example.com");
        submissionService.submit(new CreateSubmissionRequest(assignment.id(), s1.id(), "a"));
        submissionService.submit(new CreateSubmissionRequest(assignment.id(), s2.id(), "b"));

        assertThat(submissionService.findSubmissionsByAssignmentId(assignment.id())).hasSize(2);
    }

    @Test
    void findSubmissionsByStudentId_returnsList() {
        AssignmentDto a1 = createAssignment(null, null);
        AssignmentDto a2 = createAssignment(null, null);
        UserDto student = createStudent("s7@example.com");
        submissionService.submit(new CreateSubmissionRequest(a1.id(), student.id(), "a"));
        submissionService.submit(new CreateSubmissionRequest(a2.id(), student.id(), "b"));

        assertThat(submissionService.findSubmissionsByStudentId(student.id())).hasSize(2);
    }

    @Test
    void findSubmissionsByStudentId_deletedStudent_returnsEmpty() {
        AssignmentDto assignment = createAssignment(null, null);
        UserDto student = createStudent("s-del2@example.com");
        submissionService.submit(new CreateSubmissionRequest(assignment.id(), student.id(), "a"));
        userService.deleteUser(student.id());

        assertThat(submissionService.findSubmissionsByStudentId(student.id())).isEmpty();
    }

    // ---------- update content ----------

    @Test
    void updateSubmissionContent_changesContent() {
        AssignmentDto assignment = createAssignment(null, 100);
        UserDto student = createStudent("s8@example.com");
        SubmissionDto created = submissionService.submit(
            new CreateSubmissionRequest(assignment.id(), student.id(), "old"));

        SubmissionDto updated = submissionService.updateSubmissionContent(created.id(),
            new UpdateSubmissionContentRequest("new"));

        assertThat(updated.content()).isEqualTo("new");
        assertThat(updated.score()).isNull(); // не тронут
    }

    @Test
    void updateSubmissionContent_missing_throws() {
        assertThatThrownBy(() -> submissionService.updateSubmissionContent(999L,
            new UpdateSubmissionContentRequest("x")))
            .isInstanceOf(NotFoundException.class);
    }

    // ---------- grade ----------

    @Test
    void gradeSubmission_setsScoreAndFeedback() {
        AssignmentDto assignment = createAssignment(null, 100);
        UserDto student = createStudent("s9@example.com");
        UserDto teacher = createTeacher("t2@example.com");
        SubmissionDto created = submissionService.submit(
            new CreateSubmissionRequest(assignment.id(), student.id(), "a"));

        SubmissionDto graded = submissionService.gradeSubmission(created.id(),
            new GradeSubmissionRequest(teacher.id(), 85, "Good job"));

        assertThat(graded.score()).isEqualTo(85);
        assertThat(graded.feedback()).isEqualTo("Good job");
    }

    @Test
    void gradeSubmission_negativeScore_throws() {
        AssignmentDto assignment = createAssignment(null, 100);
        UserDto student = createStudent("s10@example.com");
        UserDto teacher = createTeacher("t3@example.com");
        SubmissionDto created = submissionService.submit(
            new CreateSubmissionRequest(assignment.id(), student.id(), "a"));

        assertThatThrownBy(() -> submissionService.gradeSubmission(created.id(),
            new GradeSubmissionRequest(teacher.id(), -1, null)))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessageContaining(">= 0");
    }

    @Test
    void gradeSubmission_exceedsMaxScore_throws() {
        AssignmentDto assignment = createAssignment(null, 100);
        UserDto student = createStudent("s11@example.com");
        UserDto teacher = createTeacher("t4@example.com");
        SubmissionDto created = submissionService.submit(
            new CreateSubmissionRequest(assignment.id(), student.id(), "a"));

        assertThatThrownBy(() -> submissionService.gradeSubmission(created.id(),
            new GradeSubmissionRequest(teacher.id(), 150, null)))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessageContaining("max score");
    }

    @Test
    void gradeSubmission_maxScoreNull_anyScore() {
        AssignmentDto assignment = createAssignment(null, null);
        UserDto student = createStudent("s12@example.com");
        UserDto teacher = createTeacher("t5@example.com");
        SubmissionDto created = submissionService.submit(
            new CreateSubmissionRequest(assignment.id(), student.id(), "a"));

        SubmissionDto graded = submissionService.gradeSubmission(created.id(),
            new GradeSubmissionRequest(teacher.id(), 999, null));

        assertThat(graded.score()).isEqualTo(999);
    }

    @Test
    void gradeSubmission_nonTeacherGrader_throws() {
        AssignmentDto assignment = createAssignment(null, 100);
        UserDto student = createStudent("s13@example.com");
        UserDto otherStudent = createStudent("s14@example.com");
        SubmissionDto created = submissionService.submit(
            new CreateSubmissionRequest(assignment.id(), student.id(), "a"));

        assertThatThrownBy(() -> submissionService.gradeSubmission(created.id(),
            new GradeSubmissionRequest(otherStudent.id(), 50, null)))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessageContaining("not a teacher");
    }

    @Test
    void gradeSubmission_deletedGrader_throws() {
        AssignmentDto assignment = createAssignment(null, 100);
        UserDto student = createStudent("s15@example.com");
        UserDto teacher = createTeacher("t6@example.com");
        userService.deleteUser(teacher.id());
        SubmissionDto created = submissionService.submit(
            new CreateSubmissionRequest(assignment.id(), student.id(), "a"));

        assertThatThrownBy(() -> submissionService.gradeSubmission(created.id(),
            new GradeSubmissionRequest(teacher.id(), 50, null)))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessageContaining("deleted");
    }

    @Test
    void gradeSubmission_missing_throws() {
        UserDto teacher = createTeacher("t7@example.com");

        assertThatThrownBy(() -> submissionService.gradeSubmission(999L,
            new GradeSubmissionRequest(teacher.id(), 50, null)))
            .isInstanceOf(NotFoundException.class);
    }
}