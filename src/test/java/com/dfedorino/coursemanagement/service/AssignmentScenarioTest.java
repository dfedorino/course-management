package com.dfedorino.coursemanagement.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.dfedorino.coursemanagement.domain.user.Role;
import com.dfedorino.coursemanagement.dto.assignment.AssignmentDto;
import com.dfedorino.coursemanagement.dto.assignment.CreateAssignmentRequest;
import com.dfedorino.coursemanagement.dto.assignment.CreateSubmissionRequest;
import com.dfedorino.coursemanagement.dto.course.CourseDto;
import com.dfedorino.coursemanagement.dto.course.CreateCourseRequest;
import com.dfedorino.coursemanagement.dto.lesson.CreateLessonRequest;
import com.dfedorino.coursemanagement.dto.lesson.LessonDto;
import com.dfedorino.coursemanagement.dto.module.CreateModuleRequest;
import com.dfedorino.coursemanagement.dto.module.ModuleDto;
import com.dfedorino.coursemanagement.dto.user.CreateUserRequest;
import com.dfedorino.coursemanagement.dto.user.UserDto;
import com.dfedorino.coursemanagement.repository.SubmissionRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
@DirtiesContext
class AssignmentScenarioTest {

    @Autowired
    AssignmentService assignmentService;
    @Autowired
    SubmissionService submissionService;
    @Autowired
    UserService userService;
    @Autowired
    CourseService courseService;
    @Autowired
    ModuleService moduleService;
    @Autowired
    LessonService lessonService;
    @Autowired
    SubmissionRepository submissionRepository;

    private LessonDto createLesson() {
        CourseDto course = courseService.createCourse(
            new CreateCourseRequest("C", null, null, null, null, null, null));
        ModuleDto module = moduleService.createModule(
            new CreateModuleRequest(course.id(), "M", 1, null));
        return lessonService.createLesson(
            new CreateLessonRequest(module.id(), "L", 1, null, null));
    }

    @Test
    void deleteAssignment_cascadesSubmissions() {
        LessonDto lesson = createLesson();
        AssignmentDto assignment = assignmentService.createAssignment(
            new CreateAssignmentRequest(lesson.id(), "A", null, null, 100));
        UserDto student = userService.createUser(
            new CreateUserRequest("S", "sub-del@example.com", Role.STUDENT));
        var submission = submissionService.submit(
            new CreateSubmissionRequest(assignment.id(), student.id(), "answer"));

        assignmentService.deleteAssignment(assignment.id());

        assertThat(submissionRepository.findById(submission.id())).isEmpty();
    }
}