package com.dfedorino.coursemanagement.config;

import com.dfedorino.coursemanagement.domain.user.Role;
import com.dfedorino.coursemanagement.dto.assignment.AssignmentDto;
import com.dfedorino.coursemanagement.dto.assignment.CreateAssignmentRequest;
import com.dfedorino.coursemanagement.dto.assignment.CreateSubmissionRequest;
import com.dfedorino.coursemanagement.dto.assignment.GradeSubmissionRequest;
import com.dfedorino.coursemanagement.dto.assignment.SubmissionDto;
import com.dfedorino.coursemanagement.dto.category.CategoryDto;
import com.dfedorino.coursemanagement.dto.category.CreateCategoryRequest;
import com.dfedorino.coursemanagement.dto.course.CourseDto;
import com.dfedorino.coursemanagement.dto.course.CreateCourseRequest;
import com.dfedorino.coursemanagement.dto.lesson.CreateLessonRequest;
import com.dfedorino.coursemanagement.dto.lesson.LessonDto;
import com.dfedorino.coursemanagement.dto.module.CreateModuleRequest;
import com.dfedorino.coursemanagement.dto.module.ModuleDto;
import com.dfedorino.coursemanagement.dto.quiz.AnswerOptionDto;
import com.dfedorino.coursemanagement.dto.quiz.CreateAnswerOptionRequest;
import com.dfedorino.coursemanagement.dto.quiz.CreateLessonQuizRequest;
import com.dfedorino.coursemanagement.dto.quiz.CreateQuestionRequest;
import com.dfedorino.coursemanagement.dto.quiz.QuestionDto;
import com.dfedorino.coursemanagement.dto.quiz.QuizDto;
import com.dfedorino.coursemanagement.dto.quiz.SubmitQuizRequest;
import com.dfedorino.coursemanagement.dto.review.CreateCourseReviewRequest;
import com.dfedorino.coursemanagement.dto.tag.CreateTagRequest;
import com.dfedorino.coursemanagement.dto.tag.TagDto;
import com.dfedorino.coursemanagement.dto.user.CreateUserRequest;
import com.dfedorino.coursemanagement.dto.user.UserDto;
import com.dfedorino.coursemanagement.service.AssignmentService;
import com.dfedorino.coursemanagement.service.CategoryService;
import com.dfedorino.coursemanagement.service.CourseReviewService;
import com.dfedorino.coursemanagement.service.CourseService;
import com.dfedorino.coursemanagement.service.EnrollmentService;
import com.dfedorino.coursemanagement.service.LessonService;
import com.dfedorino.coursemanagement.service.ModuleService;
import com.dfedorino.coursemanagement.service.QuizService;
import com.dfedorino.coursemanagement.service.QuizSubmissionService;
import com.dfedorino.coursemanagement.service.SubmissionService;
import com.dfedorino.coursemanagement.service.TagService;
import com.dfedorino.coursemanagement.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Set;

@Slf4j
@Component
@Profile("dev")
@ConditionalOnProperty(name = "app.demo-data.enabled", havingValue = "true", matchIfMissing = true)
@RequiredArgsConstructor
public class DemoDataInitializer implements CommandLineRunner {

    private final UserService userService;
    private final CategoryService categoryService;
    private final TagService tagService;
    private final CourseService courseService;
    private final ModuleService moduleService;
    private final LessonService lessonService;
    private final AssignmentService assignmentService;
    private final SubmissionService submissionService;
    private final QuizService quizService;
    private final QuizSubmissionService quizSubmissionService;
    private final EnrollmentService enrollmentService;
    private final CourseReviewService courseReviewService;

    @Override
    public void run(String... args) {
        if (!userService.findAllUsers().isEmpty()) {
            log.info("Demo data already present ({} users), skipping initialization",
                userService.findAllUsers().size());
            return;
        }

        log.info("Seeding demo data...");

        // ---------- users ----------
        UserDto alice = userService.createUser(new CreateUserRequest(
            "Alice Teacher", "alice@example.com", Role.TEACHER));
        UserDto bob = userService.createUser(new CreateUserRequest(
            "Bob Teacher", "bob@example.com", Role.TEACHER));
        UserDto admin = userService.createUser(new CreateUserRequest(
            "Admin", "admin@example.com", Role.ADMIN));
        UserDto charlie = userService.createUser(new CreateUserRequest(
            "Charlie Student", "charlie@example.com", Role.STUDENT));
        UserDto diana = userService.createUser(new CreateUserRequest(
            "Diana Student", "diana@example.com", Role.STUDENT));
        UserDto eve = userService.createUser(new CreateUserRequest(
            "Eve Student", "eve@example.com", Role.STUDENT));

        // ---------- categories & tags ----------
        CategoryDto programming = categoryService.createCategory(
            new CreateCategoryRequest("Programming"));
        CategoryDto design = categoryService.createCategory(
            new CreateCategoryRequest("Design"));

        TagDto java = tagService.createTag(new CreateTagRequest("Java"));
        TagDto spring = tagService.createTag(new CreateTagRequest("Spring"));
        TagDto beginner = tagService.createTag(new CreateTagRequest("Beginner"));
        TagDto advanced = tagService.createTag(new CreateTagRequest("Advanced"));

        // ---------- courses ----------
        CourseDto javaBasics = courseService.createCourse(new CreateCourseRequest(
            "Java Basics",
            "Learn Java from scratch: syntax, types, OOP",
            40, LocalDate.now(),
            programming.id(), alice.id(),
            Set.of(java.id(), beginner.id())));

        CourseDto springBoot = courseService.createCourse(new CreateCourseRequest(
            "Spring Boot in Depth",
            "Advanced Spring Boot: DI, JPA, REST",
            60, LocalDate.now(),
            programming.id(), alice.id(),
            Set.of(spring.id(), java.id(), advanced.id())));

        CourseDto uiDesign = courseService.createCourse(new CreateCourseRequest(
            "UI Design 101",
            "Design principles for developers",
            30, LocalDate.now(),
            design.id(), bob.id(),
            Set.of(beginner.id())));

        // ---------- modules & lessons (Java Basics) ----------
        ModuleDto m1 = moduleService.createModule(new CreateModuleRequest(
            javaBasics.id(), "Getting Started", 1, "Introduction to Java"));
        LessonDto l11 = lessonService.createLesson(new CreateLessonRequest(
            m1.id(), "What is Java?", 1,
            "Java is a high-level, class-based, object-oriented programming language.",
            null));
        LessonDto l12 = lessonService.createLesson(new CreateLessonRequest(
            m1.id(), "Installing JDK", 2,
            "Download and install JDK 21 from the official site.",
            "https://example.com/video/jdk-install"));

        ModuleDto m2 = moduleService.createModule(new CreateModuleRequest(
            javaBasics.id(), "Variables & Types", 2, "Primitive types in Java"));
        lessonService.createLesson(new CreateLessonRequest(
            m2.id(), "Primitive Types", 1,
            "int, long, double, boolean, char, byte, short, float",
            null));

        // ---------- assignment + submission + grading ----------
        AssignmentDto hw1 = assignmentService.createAssignment(new CreateAssignmentRequest(
            l11.id(),
            "Hello World",
            "Write a Java program that prints 'Hello, World!' to the console.",
            LocalDateTime.now().plusDays(7),
            100));

        SubmissionDto charlieSubmission = submissionService.submit(
            new CreateSubmissionRequest(hw1.id(), charlie.id(),
                "public class Main { public static void main(String[] args) { System.out.println(\"Hello, World!\"); } }"));
        submissionService.gradeSubmission(charlieSubmission.id(),
            new GradeSubmissionRequest(alice.id(), 95, "Great job! Clean code."));

        // ---------- quiz on lesson 1.1 ----------
        QuizDto quiz = quizService.createLessonQuiz(new CreateLessonQuizRequest(
            l11.id(), "Java Intro Quiz", 15));

        QuestionDto q1 = quizService.addQuestion(quiz.id(),
            new CreateQuestionRequest("What does JVM stand for?", "SINGLE_CHOICE"));
        AnswerOptionDto q1Correct = quizService.addAnswerOption(q1.id(),
            new CreateAnswerOptionRequest("Java Virtual Machine", true));
        AnswerOptionDto q1Wrong = quizService.addAnswerOption(q1.id(),
            new CreateAnswerOptionRequest("Java Very Much", false));

        QuestionDto q2 = quizService.addQuestion(quiz.id(),
            new CreateQuestionRequest("Which of these are JVM languages?", "MULTIPLE_CHOICE"));
        AnswerOptionDto q2Kotlin = quizService.addAnswerOption(q2.id(),
            new CreateAnswerOptionRequest("Kotlin", true));
        AnswerOptionDto q2Scala = quizService.addAnswerOption(q2.id(),
            new CreateAnswerOptionRequest("Scala", true));
        quizService.addAnswerOption(q2.id(),
            new CreateAnswerOptionRequest("C++", false));

        // ---------- enrollments (before reviews) ----------
        enrollmentService.enrollStudent(charlie.id(), javaBasics.id());
        enrollmentService.enrollStudent(diana.id(), javaBasics.id());
        enrollmentService.enrollStudent(eve.id(), springBoot.id());
        enrollmentService.enrollStudent(charlie.id(), uiDesign.id());

        // ---------- quiz submissions ----------
        // Charlie: all correct
        quizSubmissionService.submit(new SubmitQuizRequest(quiz.id(), charlie.id(), Map.of(
            q1.id(), Set.of(q1Correct.id()),
            q2.id(), Set.of(q2Kotlin.id(), q2Scala.id()))));
        // Diana: Q1 wrong, Q2 skipped
        quizSubmissionService.submit(new SubmitQuizRequest(quiz.id(), diana.id(), Map.of(
            q1.id(), Set.of(q1Wrong.id()))));

        // ---------- reviews (students must be enrolled) ----------
        courseReviewService.createReview(new CreateCourseReviewRequest(
            javaBasics.id(), charlie.id(), 5, "Excellent course, very clear explanations!"));
        courseReviewService.createReview(new CreateCourseReviewRequest(
            javaBasics.id(), diana.id(), 4, "Good content, but a bit fast-paced."));
        courseReviewService.createReview(new CreateCourseReviewRequest(
            uiDesign.id(), charlie.id(), 5, "Bob is a great teacher!"));

        log.info("Demo data seeded successfully.");
        log.info("  Teachers: alice@example.com, bob@example.com");
        log.info("  Students: charlie@example.com, diana@example.com, eve@example.com");
        log.info("  Admin:    admin@example.com");
        log.info("  Courses:  'Java Basics' (id={}), 'Spring Boot in Depth' (id={}), 'UI Design 101' (id={})",
            javaBasics.id(), springBoot.id(), uiDesign.id());
        log.info("  Try:      curl http://localhost:8080/api/courses");
        log.info("            curl http://localhost:8080/api/enrollments/by-course/{}", javaBasics.id());
        log.info("            curl http://localhost:8080/api/reviews/by-course/{}", javaBasics.id());
    }
}