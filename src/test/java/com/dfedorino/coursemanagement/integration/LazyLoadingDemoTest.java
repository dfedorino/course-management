package com.dfedorino.coursemanagement.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.dfedorino.coursemanagement.domain.course.CourseEntity;
import com.dfedorino.coursemanagement.domain.module.ModuleEntity;
import com.dfedorino.coursemanagement.domain.quiz.QuestionEntity;
import com.dfedorino.coursemanagement.domain.user.Role;
import com.dfedorino.coursemanagement.domain.user.UserEntity;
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
import com.dfedorino.coursemanagement.repository.CourseRepository;
import com.dfedorino.coursemanagement.repository.ModuleRepository;
import com.dfedorino.coursemanagement.repository.QuestionRepository;
import com.dfedorino.coursemanagement.repository.UserRepository;
import com.dfedorino.coursemanagement.service.AssignmentService;
import com.dfedorino.coursemanagement.service.CourseService;
import com.dfedorino.coursemanagement.service.EnrollmentService;
import com.dfedorino.coursemanagement.service.LessonService;
import com.dfedorino.coursemanagement.service.ModuleService;
import com.dfedorino.coursemanagement.service.QuizService;
import com.dfedorino.coursemanagement.service.SubmissionService;
import com.dfedorino.coursemanagement.service.UserService;
import jakarta.persistence.EntityManager;
import org.hibernate.Hibernate;
import org.hibernate.LazyInitializationException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

@SpringBootTest
@ActiveProfiles("test")
class LazyLoadingDemoTest {

    @Autowired
    UserService userService;
    @Autowired
    CourseService courseService;
    @Autowired
    EnrollmentService enrollmentService;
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
    UserRepository userRepository;
    @Autowired
    CourseRepository courseRepository;
    @Autowired
    ModuleRepository moduleRepository;
    @Autowired
    QuestionRepository questionRepository;

    @Autowired
    PlatformTransactionManager txManager;
    @Autowired
    EntityManager entityManager;

    // ==================================================================
    // 1. ПРОБЛЕМА: обращение к lazy-полю вне транзакции
    // ==================================================================

    @Test
    void userEnrollments_outsideTransaction_throws() {
        UserDto student = createStudent("lazy-1@example.com");
        CourseDto course = createCourse("LC1");
        enrollmentService.enrollStudent(student.id(), course.id());

        // findById() завершает транзакцию → entity detached
        UserEntity detached = userRepository.findById(student.id()).orElseThrow();

        assertThatThrownBy(() -> detached.getEnrollments().size())
            .isInstanceOf(LazyInitializationException.class)
            .hasMessageContaining("enrollments");
    }

    @Test
    void userSubmissions_outsideTransaction_throws() {
        UserDto student = createStudent("lazy-2@example.com");
        CourseDto course = createCourse("LC2");
        ModuleDto module = createModule(course);
        LessonDto lesson = createLesson(module);
        AssignmentDto assignment = createAssignment(lesson);
        submissionService.submit(
            new CreateSubmissionRequest(assignment.id(), student.id(), "answer"));

        UserEntity detached = userRepository.findById(student.id()).orElseThrow();

        assertThatThrownBy(() -> detached.getSubmissions().size())
            .isInstanceOf(LazyInitializationException.class)
            .hasMessageContaining("submissions");
    }

    @Test
    void courseModules_outsideTransaction_throws() {
        CourseDto course = createCourse("LC3");
        createModule(course);

        CourseEntity detached = courseRepository.findById(course.id()).orElseThrow();

        assertThatThrownBy(() -> detached.getModules().size())
            .isInstanceOf(LazyInitializationException.class)
            .hasMessageContaining("modules");
    }

    @Test
    void moduleLessons_outsideTransaction_throws() {
        CourseDto course = createCourse("LC4");
        ModuleDto module = createModule(course);
        createLesson(module);

        ModuleEntity detached = moduleRepository.findById(module.id()).orElseThrow();

        assertThatThrownBy(() -> detached.getLessons().size())
            .isInstanceOf(LazyInitializationException.class)
            .hasMessageContaining("lessons");
    }

    @Test
    void questionAnswerOptions_outsideTransaction_throws() {
        CourseDto course = createCourse("LC5");
        ModuleDto module = createModule(course);
        LessonDto lesson = createLesson(module);
        QuizDto quiz = quizService.createLessonQuiz(
            new CreateLessonQuizRequest(lesson.id(), "Q", null));
        QuestionDto question = quizService.addQuestion(quiz.id(),
            new CreateQuestionRequest("?", "SINGLE_CHOICE"));
        quizService.addAnswerOption(question.id(),
            new CreateAnswerOptionRequest("a", true));

        QuestionEntity detached = questionRepository.findById(question.id()).orElseThrow();

        assertThatThrownBy(() -> detached.getAnswerOptions().size())
            .isInstanceOf(LazyInitializationException.class)
            .hasMessageContaining("answerOptions");
    }

    @Test
    void courseManyToOneTeacher_outsideTransaction_throws() {
        UserDto teacher = createTeacher("lazy-t@example.com");
        CourseDto course = courseService.createCourse(
            new CreateCourseRequest("LC6", null, null, null, null, teacher.id(), null));

        CourseEntity detached = courseRepository.findById(course.id()).orElseThrow();

        // getTeacher() возвращает прокси; getName() триггерит lazy init
        assertThatThrownBy(() -> detached.getTeacher().getName())
            .isInstanceOf(LazyInitializationException.class);
    }

    // ==================================================================
    // 2. РЕШЕНИЕ: @Transactional держит persistence context открытым
    // ==================================================================

    @Test
    @Transactional
    void userEnrollments_insideTransactional_loadsFine() {
        UserDto student = createStudent("lazy-ok-1@example.com");
        CourseDto course = createCourse("LC7");
        enrollmentService.enrollStudent(student.id(), course.id());

        UserEntity managed = userRepository.findById(student.id()).orElseThrow();

        // Внутри транзакции lazy-коллекция загружается «по требованию»
        assertThat(managed.getEnrollments()).hasSize(1);
    }

    @Test
    @Transactional
    void courseModules_insideTransactional_loadsFine() {
        CourseDto course = createCourse("LC8");
        createModule(course);
        createModule(course);

        CourseEntity managed = courseRepository.findById(course.id()).orElseThrow();

        assertThat(managed.getModules()).hasSize(2);
    }

    // ==================================================================
    // 3. РЕШЕНИЕ: Hibernate.initialize() внутри явной транзакции
    // ==================================================================

    @Test
    void hibernateInitialize_insideExplicitTransaction_loadsFineAfterDetach() {
        UserDto student = createStudent("lazy-init@example.com");
        CourseDto course = createCourse("LC9");
        enrollmentService.enrollStudent(student.id(), course.id());

        TransactionTemplate tx = new TransactionTemplate(txManager);

        UserEntity detachedWithLoaded = tx.execute(status -> {
            UserEntity entity = userRepository.findById(student.id()).orElseThrow();
            Hibernate.initialize(entity.getEnrollments());
            return entity;
        });

        // Транзакция закрыта → entity detached, но коллекция уже инициализирована
        assertThat(detachedWithLoaded.getEnrollments()).hasSize(1);
    }

    // ==================================================================
    // 4. РЕШЕНИЕ: сервис с DTO-маппингом (production-паттерн)
    // ==================================================================

    @Test
    void serviceDto_avoidsLazyException() {
        UserDto student = createStudent("lazy-dto@example.com");
        CourseDto course = createCourse("LC10");
        enrollmentService.enrollStudent(student.id(), course.id());

        // Сервис внутри транзакции обращается к lazy-полям и упаковывает в DTO.
        // Наружу сущность не «утекает» → никаких LazyInitializationException.
        var enrollments = enrollmentService.findEnrollmentsByStudentId(student.id());

        assertThat(enrollments).hasSize(1);
        assertThat(enrollments.get(0).courseTitle()).isEqualTo("LC10");
    }

    // ==================== helpers ====================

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

    private ModuleDto createModule(CourseDto course) {
        return moduleService.createModule(
            new CreateModuleRequest(course.id(), "M", 1, null));
    }

    private LessonDto createLesson(ModuleDto module) {
        return lessonService.createLesson(
            new CreateLessonRequest(module.id(), "L", 1, null, null));
    }

    private AssignmentDto createAssignment(LessonDto lesson) {
        return assignmentService.createAssignment(
            new CreateAssignmentRequest(lesson.id(), "A", null, null, 100));
    }
}