package com.dfedorino.coursemanagement.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.dfedorino.coursemanagement.domain.user.Role;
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
import com.dfedorino.coursemanagement.dto.quiz.QuizSubmissionDto;
import com.dfedorino.coursemanagement.dto.quiz.SubmitQuizRequest;
import com.dfedorino.coursemanagement.dto.user.CreateUserRequest;
import com.dfedorino.coursemanagement.dto.user.UserDto;
import com.dfedorino.coursemanagement.repository.exception.NotFoundException;
import com.dfedorino.coursemanagement.service.exception.BusinessRuleException;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles("test")
class QuizSubmissionServiceTest {

    @Autowired
    QuizSubmissionService quizSubmissionService;
    @Autowired
    QuizService quizService;
    @Autowired
    CourseService courseService;
    @Autowired
    ModuleService moduleService;
    @Autowired
    LessonService lessonService;
    @Autowired
    UserService userService;

    private QuizDto createQuiz() {
        CourseDto course = courseService.createCourse(
            new CreateCourseRequest("C", null, null, null, null, null, null));
        ModuleDto module = moduleService.createModule(
            new CreateModuleRequest(course.id(), "M", 1, null));
        LessonDto lesson = lessonService.createLesson(
            new CreateLessonRequest(module.id(), "L", 1, null, null));
        return quizService.createLessonQuiz(new CreateLessonQuizRequest(lesson.id(), "Q", null));
    }

    private UserDto createStudent(String email) {
        return userService.createUser(new CreateUserRequest("S", email, Role.STUDENT));
    }

    // ---------- submit: simple cases ----------

    @Transactional
    @Test
    void submit_emptyAnswers_scoreZero() {
        QuizDto quiz = createQuiz();
        UserDto student = createStudent("qs1@example.com");

        QuizSubmissionDto dto = quizSubmissionService.submit(
            new SubmitQuizRequest(quiz.id(), student.id(), Map.of()));

        assertThat(dto.id()).isNotNull();
        assertThat(dto.quizId()).isEqualTo(quiz.id());
        assertThat(dto.quizTitle()).isEqualTo("Q");
        assertThat(dto.studentId()).isEqualTo(student.id());
        assertThat(dto.studentName()).isEqualTo("S");
        assertThat(dto.score()).isEqualTo(0);
        assertThat(dto.takenAt()).isNotNull();
    }

    @Transactional
    @Test
    void submit_nullAnswers_scoreZero() {
        QuizDto quiz = createQuiz();
        UserDto student = createStudent("qs-null@example.com");

        QuizSubmissionDto dto = quizSubmissionService.submit(
            new SubmitQuizRequest(quiz.id(), student.id(), null));

        assertThat(dto.score()).isEqualTo(0);
    }

    @Transactional
    @Test
    void submit_missingQuiz_throws() {
        UserDto student = createStudent("qs2@example.com");

        assertThatThrownBy(() -> quizSubmissionService.submit(
            new SubmitQuizRequest(999L, student.id(), Map.of())))
            .isInstanceOf(NotFoundException.class);
    }

    @Transactional
    @Test
    void submit_missingStudent_throws() {
        QuizDto quiz = createQuiz();

        assertThatThrownBy(() -> quizSubmissionService.submit(
            new SubmitQuizRequest(quiz.id(), 999L, Map.of())))
            .isInstanceOf(NotFoundException.class);
    }

    // ---------- submit: scoring ----------

    @DirtiesContext
    @Test
    void submit_singleChoice_correctAnswer_increments() {
        QuizDto quiz = createQuiz();
        QuestionDto q = quizService.addQuestion(quiz.id(),
            new CreateQuestionRequest("2+2?", "SINGLE_CHOICE"));
        AnswerOptionDto wrong = quizService.addAnswerOption(q.id(),
            new CreateAnswerOptionRequest("5", false));
        AnswerOptionDto right = quizService.addAnswerOption(q.id(),
            new CreateAnswerOptionRequest("4", true));
        UserDto student = createStudent("qs3@example.com");

        QuizSubmissionDto dto = quizSubmissionService.submit(
            new SubmitQuizRequest(quiz.id(), student.id(), Map.of(q.id(), Set.of(right.id()))));

        assertThat(dto.score()).isEqualTo(1);
    }

    @DirtiesContext
    @Test
    void submit_singleChoice_wrongAnswer_scoreZero() {
        QuizDto quiz = createQuiz();
        QuestionDto q = quizService.addQuestion(quiz.id(),
            new CreateQuestionRequest("2+2?", "SINGLE_CHOICE"));
        AnswerOptionDto wrong = quizService.addAnswerOption(q.id(),
            new CreateAnswerOptionRequest("5", false));
        quizService.addAnswerOption(q.id(),
            new CreateAnswerOptionRequest("4", true));
        UserDto student = createStudent("qs4@example.com");

        QuizSubmissionDto dto = quizSubmissionService.submit(
            new SubmitQuizRequest(quiz.id(), student.id(), Map.of(q.id(), Set.of(wrong.id()))));

        assertThat(dto.score()).isEqualTo(0);
    }

    @DirtiesContext
    @Test
    void submit_singleChoice_multipleOptions_throws() {
        QuizDto quiz = createQuiz();
        QuestionDto q = quizService.addQuestion(quiz.id(),
            new CreateQuestionRequest("?", "SINGLE_CHOICE"));
        AnswerOptionDto o1 = quizService.addAnswerOption(q.id(),
            new CreateAnswerOptionRequest("a", true));
        AnswerOptionDto o2 = quizService.addAnswerOption(q.id(),
            new CreateAnswerOptionRequest("b", false));
        UserDto student = createStudent("qs5@example.com");

        assertThatThrownBy(() -> quizSubmissionService.submit(
            new SubmitQuizRequest(quiz.id(), student.id(),
                Map.of(q.id(), Set.of(o1.id(), o2.id())))))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessageContaining("SINGLE_CHOICE");
    }

    @DirtiesContext
    @Test
    void submit_multipleChoice_allCorrect_increments() {
        QuizDto quiz = createQuiz();
        QuestionDto q = quizService.addQuestion(quiz.id(),
            new CreateQuestionRequest("Even numbers?", "MULTIPLE_CHOICE"));
        AnswerOptionDto two = quizService.addAnswerOption(q.id(),
            new CreateAnswerOptionRequest("2", true));
        AnswerOptionDto three = quizService.addAnswerOption(q.id(),
            new CreateAnswerOptionRequest("3", false));
        AnswerOptionDto four = quizService.addAnswerOption(q.id(),
            new CreateAnswerOptionRequest("4", true));
        UserDto student = createStudent("qs6@example.com");

        QuizSubmissionDto dto = quizSubmissionService.submit(
            new SubmitQuizRequest(quiz.id(), student.id(),
                Map.of(q.id(), Set.of(two.id(), four.id()))));

        assertThat(dto.score()).isEqualTo(1);
    }

    @DirtiesContext
    @Test
    void submit_multipleChoice_partial_noIncrement() {
        QuizDto quiz = createQuiz();
        QuestionDto q = quizService.addQuestion(quiz.id(),
            new CreateQuestionRequest("Even?", "MULTIPLE_CHOICE"));
        AnswerOptionDto two = quizService.addAnswerOption(q.id(),
            new CreateAnswerOptionRequest("2", true));
        quizService.addAnswerOption(q.id(),
            new CreateAnswerOptionRequest("4", true));
        UserDto student = createStudent("qs7@example.com");

        QuizSubmissionDto dto = quizSubmissionService.submit(
            new SubmitQuizRequest(quiz.id(), student.id(), Map.of(q.id(), Set.of(two.id()))));

        assertThat(dto.score()).isEqualTo(0);
    }

    @DirtiesContext
    @Test
    void submit_unansweredQuestion_countsAsWrong() {
        QuizDto quiz = createQuiz();
        QuestionDto q1 = quizService.addQuestion(quiz.id(),
            new CreateQuestionRequest("Q1", "SINGLE_CHOICE"));
        AnswerOptionDto right1 = quizService.addAnswerOption(q1.id(),
            new CreateAnswerOptionRequest("a", true));
        quizService.addQuestion(quiz.id(), new CreateQuestionRequest("Q2", "SINGLE_CHOICE"));
        UserDto student = createStudent("qs8@example.com");

        // отвечаем на Q1, игнорируем Q2
        QuizSubmissionDto dto = quizSubmissionService.submit(
            new SubmitQuizRequest(quiz.id(), student.id(), Map.of(q1.id(), Set.of(right1.id()))));

        assertThat(dto.score()).isEqualTo(1);
    }

    @DirtiesContext
    @Test
    void submit_multipleQuestions_mixedScore() {
        QuizDto quiz = createQuiz();
        QuestionDto q1 = quizService.addQuestion(quiz.id(),
            new CreateQuestionRequest("Q1", "SINGLE_CHOICE"));
        AnswerOptionDto a1 = quizService.addAnswerOption(q1.id(),
            new CreateAnswerOptionRequest("a", true));
        QuestionDto q2 = quizService.addQuestion(quiz.id(),
            new CreateQuestionRequest("Q2", "SINGLE_CHOICE"));
        AnswerOptionDto b1 = quizService.addAnswerOption(q2.id(),
            new CreateAnswerOptionRequest("b", false));
        AnswerOptionDto b2 = quizService.addAnswerOption(q2.id(),
            new CreateAnswerOptionRequest("b2", true));
        UserDto student = createStudent("qs9@example.com");

        // q1 верно, q2 неверно
        QuizSubmissionDto dto = quizSubmissionService.submit(
            new SubmitQuizRequest(quiz.id(), student.id(),
                Map.of(q1.id(), Set.of(a1.id()), q2.id(), Set.of(b1.id()))));

        assertThat(dto.score()).isEqualTo(1);
    }

    // ---------- submit: validation ----------

    @Transactional
    @Test
    void submit_questionFromAnotherQuiz_throws() {
        QuizDto quiz1 = createQuiz();
        QuizDto quiz2 = createQuiz();
        QuestionDto qFromQuiz2 = quizService.addQuestion(quiz2.id(),
            new CreateQuestionRequest("?", "SINGLE_CHOICE"));
        AnswerOptionDto opt = quizService.addAnswerOption(qFromQuiz2.id(),
            new CreateAnswerOptionRequest("a", true));
        UserDto student = createStudent("qs10@example.com");

        assertThatThrownBy(() -> quizSubmissionService.submit(
            new SubmitQuizRequest(quiz1.id(), student.id(),
                Map.of(qFromQuiz2.id(), Set.of(opt.id())))))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessageContaining("does not belong to quiz");
    }

    @Transactional
    @Test
    void submit_optionFromAnotherQuestion_throws() {
        QuizDto quiz = createQuiz();
        QuestionDto q1 = quizService.addQuestion(quiz.id(),
            new CreateQuestionRequest("Q1", "SINGLE_CHOICE"));
        QuestionDto q2 = quizService.addQuestion(quiz.id(),
            new CreateQuestionRequest("Q2", "SINGLE_CHOICE"));
        AnswerOptionDto optOfQ2 = quizService.addAnswerOption(q2.id(),
            new CreateAnswerOptionRequest("a", true));
        UserDto student = createStudent("qs11@example.com");

        assertThatThrownBy(() -> quizSubmissionService.submit(
            new SubmitQuizRequest(quiz.id(), student.id(),
                Map.of(q1.id(), Set.of(optOfQ2.id())))))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessageContaining("does not belong to question");
    }

    // ---------- submit: multiple attempts ----------

    @Transactional
    @Test
    void submit_multipleTimes_allPersisted() {
        QuizDto quiz = createQuiz();
        UserDto student = createStudent("qs12@example.com");

        quizSubmissionService.submit(new SubmitQuizRequest(quiz.id(), student.id(), Map.of()));
        quizSubmissionService.submit(new SubmitQuizRequest(quiz.id(), student.id(), Map.of()));

        assertThat(quizSubmissionService.findSubmissionsByStudentId(student.id())).hasSize(2);
    }

    // ---------- find ----------

    @Transactional
    @Test
    void findSubmissionById_missing_returnsEmpty() {
        assertThat(quizSubmissionService.findSubmissionById(999L)).isEmpty();
    }

    @DirtiesContext
    @Test
    void findSubmissionsByQuizId_returnsList() {
        QuizDto quiz = createQuiz();
        UserDto s1 = createStudent("qs13@example.com");
        UserDto s2 = createStudent("qs14@example.com");
        quizSubmissionService.submit(new SubmitQuizRequest(quiz.id(), s1.id(), Map.of()));
        quizSubmissionService.submit(new SubmitQuizRequest(quiz.id(), s2.id(), Map.of()));

        assertThat(quizSubmissionService.findSubmissionsByQuizId(quiz.id())).hasSize(2);
    }

    @Transactional
    @Test
    void findSubmissionsByQuizId_deletedStudent_excluded() {
        QuizDto quiz = createQuiz();
        UserDto s1 = createStudent("qs15@example.com");
        UserDto s2 = createStudent("qs16@example.com");
        quizSubmissionService.submit(new SubmitQuizRequest(quiz.id(), s1.id(), Map.of()));
        quizSubmissionService.submit(new SubmitQuizRequest(quiz.id(), s2.id(), Map.of()));
        userService.deleteUser(s2.id());

        assertThat(quizSubmissionService.findSubmissionsByQuizId(quiz.id()))
            .extracting(QuizSubmissionDto::studentId)
            .containsExactly(s1.id());
    }

    @Transactional
    @Test
    void findSubmissionsByStudentId_returnsList() {
        QuizDto q1 = createQuiz();
        QuizDto q2 = createQuiz();
        UserDto student = createStudent("qs17@example.com");
        quizSubmissionService.submit(new SubmitQuizRequest(q1.id(), student.id(), Map.of()));
        quizSubmissionService.submit(new SubmitQuizRequest(q2.id(), student.id(), Map.of()));

        assertThat(quizSubmissionService.findSubmissionsByStudentId(student.id())).hasSize(2);
    }

    @Transactional
    @Test
    void findSubmissionsByStudentId_deletedStudent_returnsEmpty() {
        QuizDto quiz = createQuiz();
        UserDto student = createStudent("qs18@example.com");
        quizSubmissionService.submit(new SubmitQuizRequest(quiz.id(), student.id(), Map.of()));
        userService.deleteUser(student.id());

        assertThat(quizSubmissionService.findSubmissionsByStudentId(student.id())).isEmpty();
    }
}