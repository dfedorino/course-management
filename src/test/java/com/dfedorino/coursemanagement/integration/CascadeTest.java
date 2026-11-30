package com.dfedorino.coursemanagement.integration;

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
import com.dfedorino.coursemanagement.dto.quiz.CreateAnswerOptionRequest;
import com.dfedorino.coursemanagement.dto.quiz.CreateLessonQuizRequest;
import com.dfedorino.coursemanagement.dto.quiz.CreateQuestionRequest;
import com.dfedorino.coursemanagement.dto.quiz.QuestionDto;
import com.dfedorino.coursemanagement.dto.quiz.QuizDto;
import com.dfedorino.coursemanagement.dto.user.CreateUserRequest;
import com.dfedorino.coursemanagement.dto.user.UserDto;
import com.dfedorino.coursemanagement.repository.LessonRepository;
import com.dfedorino.coursemanagement.repository.QuizRepository;
import com.dfedorino.coursemanagement.repository.QuizSubmissionRepository;
import com.dfedorino.coursemanagement.repository.SubmissionRepository;
import com.dfedorino.coursemanagement.service.AssignmentService;
import com.dfedorino.coursemanagement.service.CourseService;
import com.dfedorino.coursemanagement.service.LessonService;
import com.dfedorino.coursemanagement.service.ModuleService;
import com.dfedorino.coursemanagement.service.QuizService;
import com.dfedorino.coursemanagement.service.QuizSubmissionService;
import com.dfedorino.coursemanagement.service.SubmissionService;
import com.dfedorino.coursemanagement.service.UserService;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class CascadeTest {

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
    @Autowired
    QuizService quizService;
    @Autowired
    QuizSubmissionService quizSubmissionService;

    @Autowired
    SubmissionRepository submissionRepository;
    @Autowired
    QuizRepository quizRepository;
    @Autowired
    QuizSubmissionRepository quizSubmissionRepository;
    @Autowired
    LessonRepository lessonRepository;
    @Autowired
    JdbcTemplate jdbcTemplate;

    @AfterEach
    void cleanUp() {
        // Порядок важен: сначала дети, потом родители (FK)
        jdbcTemplate.execute("DELETE FROM quiz_submissions");
        jdbcTemplate.execute("DELETE FROM answer_options");
        jdbcTemplate.execute("DELETE FROM questions");
        jdbcTemplate.execute("DELETE FROM quizzes");
        jdbcTemplate.execute("DELETE FROM submissions");
        jdbcTemplate.execute("DELETE FROM assignments");
        jdbcTemplate.execute("DELETE FROM lessons");
        jdbcTemplate.execute("DELETE FROM modules");
        jdbcTemplate.execute("DELETE FROM enrollments");
        jdbcTemplate.execute("DELETE FROM course_reviews");
        jdbcTemplate.execute("DELETE FROM course_tag");
        jdbcTemplate.execute("DELETE FROM courses");
        jdbcTemplate.execute("DELETE FROM categories");
        jdbcTemplate.execute("DELETE FROM tags");
        jdbcTemplate.execute("DELETE FROM users");
    }

    @Test
    void deleteAssignment_cascadesSubmissions() {
        LessonDto lesson = createLesson();
        AssignmentDto assignment = assignmentService.createAssignment(
            new CreateAssignmentRequest(lesson.id(), "HW", null, null, 100));
        UserDto student = userService.createUser(
            new CreateUserRequest("S", "cascade-s1@example.com", Role.STUDENT));
        var submission = submissionService.submit(
            new CreateSubmissionRequest(assignment.id(), student.id(), "answer"));

        assignmentService.deleteAssignment(assignment.id());

        assertThat(submissionRepository.findById(submission.id())).isEmpty();
    }

    @Test
    void deleteLesson_cascadesAssignmentsAndSubmissions() {
        LessonDto lesson = createLesson();
        AssignmentDto assignment = assignmentService.createAssignment(
            new CreateAssignmentRequest(lesson.id(), "HW", null, null, null));
        UserDto student = userService.createUser(
            new CreateUserRequest("S", "cascade-s2@example.com", Role.STUDENT));
        var submission = submissionService.submit(
            new CreateSubmissionRequest(assignment.id(), student.id(), "answer"));

        lessonService.deleteLesson(lesson.id());

        assertThat(submissionRepository.findById(submission.id())).isEmpty();
        assertThat(lessonRepository.findById(lesson.id())).isEmpty();
    }

    @Test
    void deleteLesson_cascadesQuizAndQuizSubmissions() {
        LessonDto lesson = createLesson();
        QuizDto quiz = quizService.createLessonQuiz(
            new CreateLessonQuizRequest(lesson.id(), "Q", null));
        QuestionDto question = quizService.addQuestion(quiz.id(),
            new CreateQuestionRequest("2+2?", "SINGLE_CHOICE"));
        quizService.addAnswerOption(question.id(),
            new CreateAnswerOptionRequest("4", true));
        UserDto student = userService.createUser(
            new CreateUserRequest("S", "cascade-s3@example.com", Role.STUDENT));
        quizSubmissionService.submit(
            new com.dfedorino.coursemanagement.dto.quiz.SubmitQuizRequest(
                quiz.id(), student.id(), Map.of()));

        lessonService.deleteLesson(lesson.id());

        assertThat(quizRepository.findById(quiz.id())).isEmpty();
        assertThat(quizSubmissionRepository.findAll()).isEmpty();
    }

    @Test
    void deleteModule_cascadesLessonsAndQuizzes() {
        CourseDto course = courseService.createCourse(
            new CreateCourseRequest("C", null, null, null, null, null, null));
        ModuleDto module = moduleService.createModule(
            new CreateModuleRequest(course.id(), "M", 1, null));
        LessonDto lesson = lessonService.createLesson(
            new CreateLessonRequest(module.id(), "L", 1, null, null));
        QuizDto quiz = quizService.createLessonQuiz(
            new CreateLessonQuizRequest(lesson.id(), "Q", null));

        moduleService.deleteModule(module.id());

        assertThat(lessonRepository.findById(lesson.id())).isEmpty();
        assertThat(quizRepository.findById(quiz.id())).isEmpty();
    }

    @Test
    void deleteUser_preservesRelatedEntities() {
        // Soft delete не удаляет связанные записи — это ключевое отличие от жёсткого delete
        LessonDto lesson = createLesson();
        AssignmentDto assignment = assignmentService.createAssignment(
            new CreateAssignmentRequest(lesson.id(), "HW", null, null, null));
        UserDto student = userService.createUser(
            new CreateUserRequest("S", "cascade-s4@example.com", Role.STUDENT));
        var submission = submissionService.submit(
            new CreateSubmissionRequest(assignment.id(), student.id(), "answer"));

        userService.deleteUser(student.id());

        // submission и assignment остались в БД
        assertThat(submissionRepository.findById(submission.id())).isPresent();
    }

    // ---------- helpers ----------

    private LessonDto createLesson() {
        CourseDto course = courseService.createCourse(
            new CreateCourseRequest("C", null, null, null, null, null, null));
        ModuleDto module = moduleService.createModule(
            new CreateModuleRequest(course.id(), "M", 1, null));
        return lessonService.createLesson(
            new CreateLessonRequest(module.id(), "L", 1, null, null));
    }
}