package com.dfedorino.coursemanagement.service;

import com.dfedorino.coursemanagement.dto.assignment.AssignmentDto;
import com.dfedorino.coursemanagement.dto.assignment.CreateAssignmentRequest;
import com.dfedorino.coursemanagement.dto.assignment.CreateSubmissionRequest;
import com.dfedorino.coursemanagement.dto.assignment.UpdateAssignmentRequest;
import com.dfedorino.coursemanagement.dto.course.CourseDto;
import com.dfedorino.coursemanagement.dto.course.CreateCourseRequest;
import com.dfedorino.coursemanagement.dto.lesson.CreateLessonRequest;
import com.dfedorino.coursemanagement.dto.lesson.LessonDto;
import com.dfedorino.coursemanagement.dto.module.CreateModuleRequest;
import com.dfedorino.coursemanagement.dto.module.ModuleDto;
import com.dfedorino.coursemanagement.dto.user.CreateUserRequest;
import com.dfedorino.coursemanagement.dto.user.UserDto;
import com.dfedorino.coursemanagement.domain.user.Role;
import com.dfedorino.coursemanagement.repository.exception.NotFoundException;
import com.dfedorino.coursemanagement.repository.AssignmentRepository;
import com.dfedorino.coursemanagement.repository.SubmissionRepository;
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
class AssignmentServiceTest {

    @Autowired AssignmentService assignmentService;
    @Autowired SubmissionService submissionService;
    @Autowired UserService userService;
    @Autowired CourseService courseService;
    @Autowired ModuleService moduleService;
    @Autowired LessonService lessonService;
    @Autowired AssignmentRepository assignmentRepository;
    @Autowired SubmissionRepository submissionRepository;

    private LessonDto createLesson() {
        CourseDto course = courseService.createCourse(
            new CreateCourseRequest("C", null, null, null, null, null, null));
        ModuleDto module = moduleService.createModule(
            new CreateModuleRequest(course.id(), "M", 1, null));
        return lessonService.createLesson(
            new CreateLessonRequest(module.id(), "L", 1, null, null));
    }

    @Test
    void createAssignment_savesAssignment() {
        LessonDto lesson = createLesson();
        LocalDateTime due = LocalDateTime.now().plusDays(7);

        AssignmentDto dto = assignmentService.createAssignment(
            new CreateAssignmentRequest(lesson.id(), "HW1", "desc", due, 100));

        assertThat(dto.id()).isNotNull();
        assertThat(dto.lessonId()).isEqualTo(lesson.id());
        assertThat(dto.lessonTitle()).isEqualTo("L");
        assertThat(dto.title()).isEqualTo("HW1");
        assertThat(dto.dueDate()).isEqualTo(due);
        assertThat(dto.maxScore()).isEqualTo(100);
        assertThat(assignmentService.findAssignmentById(dto.id())).isPresent();
    }

    @Test
    void createAssignment_missingLesson_throws() {
        assertThatThrownBy(() -> assignmentService.createAssignment(
            new CreateAssignmentRequest(999L, "HW", null, null, null)))
            .isInstanceOf(NotFoundException.class);
    }

    @Test
    void findAssignmentById_missing_returnsEmpty() {
        assertThat(assignmentService.findAssignmentById(999L)).isEmpty();
    }

    @Test
    void findAssignmentsByLessonId_returnsList() {
        LessonDto lesson = createLesson();
        assignmentService.createAssignment(
            new CreateAssignmentRequest(lesson.id(), "A1", null, null, 10));
        assignmentService.createAssignment(
            new CreateAssignmentRequest(lesson.id(), "A2", null, null, 20));

        List<AssignmentDto> list = assignmentService.findAssignmentsByLessonId(lesson.id());

        assertThat(list).hasSize(2);
        assertThat(list).extracting(AssignmentDto::title).containsExactlyInAnyOrder("A1", "A2");
    }

    @Test
    void updateAssignment_changesFields() {
        LessonDto lesson = createLesson();
        AssignmentDto created = assignmentService.createAssignment(
            new CreateAssignmentRequest(lesson.id(), "Old", "old d", null, 100));

        AssignmentDto updated = assignmentService.updateAssignment(created.id(),
            new UpdateAssignmentRequest("New", null, LocalDateTime.now().plusDays(1), 50));

        assertThat(updated.title()).isEqualTo("New");
        assertThat(updated.description()).isEqualTo("old d"); // null → не тронут
        assertThat(updated.maxScore()).isEqualTo(50);
    }

    @Test
    void updateAssignment_missing_throws() {
        assertThatThrownBy(() -> assignmentService.updateAssignment(999L,
            new UpdateAssignmentRequest("X", null, null, null)))
            .isInstanceOf(NotFoundException.class);
    }

    @Test
    void deleteAssignment_removesAssignment() {
        LessonDto lesson = createLesson();
        AssignmentDto created = assignmentService.createAssignment(
            new CreateAssignmentRequest(lesson.id(), "ToDelete", null, null, null));

        assignmentService.deleteAssignment(created.id());

        assertThat(assignmentService.findAssignmentById(created.id())).isEmpty();
    }

    @Test
    void deleteAssignment_missing_throws() {
        assertThatThrownBy(() -> assignmentService.deleteAssignment(999L))
            .isInstanceOf(NotFoundException.class);
    }
}