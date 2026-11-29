package com.dfedorino.coursemanagement.service;

import com.dfedorino.coursemanagement.dto.course.CourseDto;
import com.dfedorino.coursemanagement.dto.course.CreateCourseRequest;
import com.dfedorino.coursemanagement.dto.lesson.CreateLessonRequest;
import com.dfedorino.coursemanagement.dto.lesson.LessonDto;
import com.dfedorino.coursemanagement.dto.module.CreateModuleRequest;
import com.dfedorino.coursemanagement.dto.module.ModuleDto;
import com.dfedorino.coursemanagement.dto.quiz.AnswerOptionDto;
import com.dfedorino.coursemanagement.dto.quiz.CreateAnswerOptionRequest;
import com.dfedorino.coursemanagement.dto.quiz.CreateCourseQuizRequest;
import com.dfedorino.coursemanagement.dto.quiz.CreateLessonQuizRequest;
import com.dfedorino.coursemanagement.dto.quiz.CreateModuleQuizRequest;
import com.dfedorino.coursemanagement.dto.quiz.CreateQuestionRequest;
import com.dfedorino.coursemanagement.dto.quiz.QuestionDto;
import com.dfedorino.coursemanagement.dto.quiz.QuizDto;
import com.dfedorino.coursemanagement.dto.quiz.UpdateQuizRequest;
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
class QuizServiceTest {

    @Autowired QuizService quizService;
    @Autowired CourseService courseService;
    @Autowired ModuleService moduleService;
    @Autowired LessonService lessonService;

    private LessonDto createLesson() {
        CourseDto course = courseService.createCourse(
            new CreateCourseRequest("C", null, null, null, null, null, null));
        ModuleDto module = moduleService.createModule(
            new CreateModuleRequest(course.id(), "M", 1, null));
        return lessonService.createLesson(
            new CreateLessonRequest(module.id(), "L", 1, null, null));
    }

    // ---------- create ----------

    @Test
    void createLessonQuiz_saves() {
        LessonDto lesson = createLesson();
        QuizDto dto = quizService.createLessonQuiz(
            new CreateLessonQuizRequest(lesson.id(), "Q", 30));

        assertThat(dto.id()).isNotNull();
        assertThat(dto.title()).isEqualTo("Q");
        assertThat(dto.timeLimit()).isEqualTo(30);
        assertThat(dto.quizType()).isEqualTo("LESSON");
        assertThat(dto.lessonId()).isEqualTo(lesson.id());
        assertThat(dto.moduleId()).isNull();
        assertThat(dto.courseId()).isNull();
    }

    @Test
    void createModuleQuiz_saves() {
        CourseDto course = courseService.createCourse(
            new CreateCourseRequest("C", null, null, null, null, null, null));
        ModuleDto module = moduleService.createModule(
            new CreateModuleRequest(course.id(), "M", 1, null));
        QuizDto dto = quizService.createModuleQuiz(
            new CreateModuleQuizRequest(module.id(), "Q", 20));

        assertThat(dto.quizType()).isEqualTo("MODULE");
        assertThat(dto.moduleId()).isEqualTo(module.id());
        assertThat(dto.lessonId()).isNull();
        assertThat(dto.courseId()).isNull();
    }

    @Test
    void createCourseQuiz_saves() {
        CourseDto course = courseService.createCourse(
            new CreateCourseRequest("C", null, null, null, null, null, null));
        QuizDto dto = quizService.createCourseQuiz(
            new CreateCourseQuizRequest(course.id(), "Q", null));

        assertThat(dto.quizType()).isEqualTo("COURSE");
        assertThat(dto.courseId()).isEqualTo(course.id());
        assertThat(dto.timeLimit()).isNull();
    }

    @Test
    void createLessonQuiz_missingLesson_throws() {
        assertThatThrownBy(() -> quizService.createLessonQuiz(
            new CreateLessonQuizRequest(999L, "Q", null)))
            .isInstanceOf(NotFoundException.class);
    }

    // ---------- find ----------

    @Test
    void findQuizById_missing_returnsEmpty() {
        assertThat(quizService.findQuizById(999L)).isEmpty();
    }

    @Test
    void findQuizById_existing_returnsQuiz() {
        LessonDto lesson = createLesson();
        QuizDto created = quizService.createLessonQuiz(
            new CreateLessonQuizRequest(lesson.id(), "Q", 10));

        assertThat(quizService.findQuizById(created.id()))
            .isPresent()
            .get()
            .extracting(QuizDto::title)
            .isEqualTo("Q");
    }

    // ---------- update / delete ----------

    @Test
    void updateQuiz_changesFields() {
        LessonDto lesson = createLesson();
        QuizDto created = quizService.createLessonQuiz(
            new CreateLessonQuizRequest(lesson.id(), "Old", 10));

        QuizDto updated = quizService.updateQuiz(created.id(),
            new UpdateQuizRequest("New", 20));

        assertThat(updated.title()).isEqualTo("New");
        assertThat(updated.timeLimit()).isEqualTo(20);
    }

    @Test
    void updateQuiz_missing_throws() {
        assertThatThrownBy(() -> quizService.updateQuiz(999L,
            new UpdateQuizRequest("X", null)))
            .isInstanceOf(NotFoundException.class);
    }

    @Test
    void deleteQuiz_removes() {
        LessonDto lesson = createLesson();
        QuizDto created = quizService.createLessonQuiz(
            new CreateLessonQuizRequest(lesson.id(), "Q", null));

        quizService.deleteQuiz(created.id());

        assertThat(quizService.findQuizById(created.id())).isEmpty();
    }

    @Test
    void deleteQuiz_missing_throws() {
        assertThatThrownBy(() -> quizService.deleteQuiz(999L))
            .isInstanceOf(NotFoundException.class);
    }

    // ---------- questions ----------

    @Test
    void addQuestion_saves() {
        LessonDto lesson = createLesson();
        QuizDto quiz = quizService.createLessonQuiz(
            new CreateLessonQuizRequest(lesson.id(), "Q", null));

        QuestionDto dto = quizService.addQuestion(quiz.id(),
            new CreateQuestionRequest("2+2?", "SINGLE_CHOICE"));

        assertThat(dto.id()).isNotNull();
        assertThat(dto.quizId()).isEqualTo(quiz.id());
        assertThat(dto.text()).isEqualTo("2+2?");
        assertThat(dto.type()).isEqualTo("SINGLE_CHOICE");
        assertThat(dto.options()).isEmpty();
    }

    @Test
    void addQuestion_missingQuiz_throws() {
        assertThatThrownBy(() -> quizService.addQuestion(999L,
            new CreateQuestionRequest("Q", "SINGLE_CHOICE")))
            .isInstanceOf(NotFoundException.class);
    }

    @Test
    void addQuestion_invalidType_throws() {
        LessonDto lesson = createLesson();
        QuizDto quiz = quizService.createLessonQuiz(
            new CreateLessonQuizRequest(lesson.id(), "Q", null));

        assertThatThrownBy(() -> quizService.addQuestion(quiz.id(),
            new CreateQuestionRequest("Q", "UNKNOWN")))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessageContaining("Invalid question type");
    }

    @Test
    void findQuestionsByQuizId_returnsList() {
        LessonDto lesson = createLesson();
        QuizDto quiz = quizService.createLessonQuiz(
            new CreateLessonQuizRequest(lesson.id(), "Q", null));
        quizService.addQuestion(quiz.id(), new CreateQuestionRequest("Q1", "SINGLE_CHOICE"));
        quizService.addQuestion(quiz.id(), new CreateQuestionRequest("Q2", "MULTIPLE_CHOICE"));

        List<QuestionDto> list = quizService.findQuestionsByQuizId(quiz.id());

        assertThat(list).hasSize(2);
        assertThat(list).extracting(QuestionDto::text).containsExactlyInAnyOrder("Q1", "Q2");
    }

    @Test
    void findQuestionsByQuizId_missingQuiz_throws() {
        assertThatThrownBy(() -> quizService.findQuestionsByQuizId(999L))
            .isInstanceOf(NotFoundException.class);
    }

    @Test
    void deleteQuestion_removesWithOptions() {
        LessonDto lesson = createLesson();
        QuizDto quiz = quizService.createLessonQuiz(
            new CreateLessonQuizRequest(lesson.id(), "Q", null));
        QuestionDto question = quizService.addQuestion(quiz.id(),
            new CreateQuestionRequest("Q?", "SINGLE_CHOICE"));
        quizService.addAnswerOption(question.id(),
            new CreateAnswerOptionRequest("Yes", true));

        quizService.deleteQuestion(question.id());

        assertThat(quizService.findQuestionById(question.id())).isEmpty();
    }

    // ---------- answer options ----------

    @Test
    void addAnswerOption_saves() {
        LessonDto lesson = createLesson();
        QuizDto quiz = quizService.createLessonQuiz(
            new CreateLessonQuizRequest(lesson.id(), "Q", null));
        QuestionDto question = quizService.addQuestion(quiz.id(),
            new CreateQuestionRequest("Q?", "SINGLE_CHOICE"));

        AnswerOptionDto dto = quizService.addAnswerOption(question.id(),
            new CreateAnswerOptionRequest("Yes", true));

        assertThat(dto.id()).isNotNull();
        assertThat(dto.questionId()).isEqualTo(question.id());
        assertThat(dto.text()).isEqualTo("Yes");
        assertThat(dto.isCorrect()).isTrue();
    }

    @Test
    void addAnswerOption_missingQuestion_throws() {
        assertThatThrownBy(() -> quizService.addAnswerOption(999L,
            new CreateAnswerOptionRequest("Yes", true)))
            .isInstanceOf(NotFoundException.class);
    }

    @Test
    void deleteAnswerOption_removes() {
        LessonDto lesson = createLesson();
        QuizDto quiz = quizService.createLessonQuiz(
            new CreateLessonQuizRequest(lesson.id(), "Q", null));
        QuestionDto question = quizService.addQuestion(quiz.id(),
            new CreateQuestionRequest("Q?", "SINGLE_CHOICE"));
        AnswerOptionDto option = quizService.addAnswerOption(question.id(),
            new CreateAnswerOptionRequest("Yes", true));

        quizService.deleteAnswerOption(option.id());

        var reloaded = quizService.findQuestionById(question.id()).orElseThrow();
        assertThat(reloaded.options()).isEmpty();
    }

    @Test
    void deleteAnswerOption_missing_throws() {
        assertThatThrownBy(() -> quizService.deleteAnswerOption(999L))
            .isInstanceOf(NotFoundException.class);
    }
}