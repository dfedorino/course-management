package com.dfedorino.coursemanagement.controller;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
import com.dfedorino.coursemanagement.service.CourseService;
import com.dfedorino.coursemanagement.service.LessonService;
import com.dfedorino.coursemanagement.service.ModuleService;
import com.dfedorino.coursemanagement.service.QuizService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class QuizControllerTest {

    @Autowired
    MockMvc mockMvc;
    @Autowired
    ObjectMapper objectMapper;
    @Autowired
    CourseService courseService;
    @Autowired
    ModuleService moduleService;
    @Autowired
    LessonService lessonService;
    @Autowired
    QuizService quizService;

    private LessonDto createLesson() {
        CourseDto course = courseService.createCourse(
            new CreateCourseRequest("QC-C", null, null, null, null, null, null));
        ModuleDto module = moduleService.createModule(
            new CreateModuleRequest(course.id(), "M", 1, null));
        return lessonService.createLesson(
            new CreateLessonRequest(module.id(), "L", 1, null, null));
    }

    // ---------- create ----------

    @Test
    void createLessonQuiz_returns201() throws Exception {
        LessonDto lesson = createLesson();
        var body = new CreateLessonQuizRequest(lesson.id(), "Q", 30);

        mockMvc.perform(post("/api/quizzes/lesson")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
            .andExpect(status().isCreated())
            .andExpect(header().string("Location", containsString("/api/quizzes/")))
            .andExpect(jsonPath("$.quizType").value("LESSON"))
            .andExpect(jsonPath("$.lessonId").value(lesson.id()))
            .andExpect(jsonPath("$.title").value("Q"));
    }

    @Test
    void createModuleQuiz_returns201() throws Exception {
        CourseDto course = courseService.createCourse(
            new CreateCourseRequest("QC-C2", null, null, null, null, null, null));
        ModuleDto module = moduleService.createModule(
            new CreateModuleRequest(course.id(), "M", 1, null));
        var body = new CreateModuleQuizRequest(module.id(), "Q", 20);

        mockMvc.perform(post("/api/quizzes/module")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.quizType").value("MODULE"))
            .andExpect(jsonPath("$.moduleId").value(module.id()));
    }

    @Test
    void createCourseQuiz_returns201() throws Exception {
        CourseDto course = courseService.createCourse(
            new CreateCourseRequest("QC-C3", null, null, null, null, null, null));
        var body = new CreateCourseQuizRequest(course.id(), "Final", null);

        mockMvc.perform(post("/api/quizzes/course")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.quizType").value("COURSE"))
            .andExpect(jsonPath("$.courseId").value(course.id()));
    }

    @Test
    void createLessonQuiz_blankTitle_returns400() throws Exception {
        LessonDto lesson = createLesson();
        String body = "{\"lessonId\":" + lesson.id() + ",\"title\":\"\"}";

        mockMvc.perform(post("/api/quizzes/lesson")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value(containsString("title")));
    }

    @Test
    void createLessonQuiz_missingLesson_returns404() throws Exception {
        String body = "{\"lessonId\":999,\"title\":\"Q\"}";

        mockMvc.perform(post("/api/quizzes/lesson")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isNotFound());
    }

    // ---------- read ----------

    @Test
    void findById_missing_returns404() throws Exception {
        mockMvc.perform(get("/api/quizzes/{id}", 999L))
            .andExpect(status().isNotFound());
    }

    @Test
    void findById_existing_returns200() throws Exception {
        LessonDto lesson = createLesson();
        QuizDto created = quizService.createLessonQuiz(
            new CreateLessonQuizRequest(lesson.id(), "Q", 30));

        mockMvc.perform(get("/api/quizzes/{id}", created.id()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.title").value("Q"));
    }

    @Test
    void findQuestions_returnsList() throws Exception {
        LessonDto lesson = createLesson();
        QuizDto quiz = quizService.createLessonQuiz(
            new CreateLessonQuizRequest(lesson.id(), "Q", null));
        quizService.addQuestion(quiz.id(), new CreateQuestionRequest("Q1", "SINGLE_CHOICE"));
        quizService.addQuestion(quiz.id(), new CreateQuestionRequest("Q2", "MULTIPLE_CHOICE"));

        mockMvc.perform(get("/api/quizzes/{id}/questions", quiz.id()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[*].text", containsInAnyOrder("Q1", "Q2")));
    }

    @Test
    void findQuestions_missingQuiz_returns404() throws Exception {
        mockMvc.perform(get("/api/quizzes/{id}/questions", 999L))
            .andExpect(status().isNotFound());
    }

    @Test
    void findQuestionById_missing_returns404() throws Exception {
        mockMvc.perform(get("/api/quizzes/questions/{id}", 999L))
            .andExpect(status().isNotFound());
    }

    // ---------- update ----------

    @Test
    void update_returns200() throws Exception {
        LessonDto lesson = createLesson();
        QuizDto created = quizService.createLessonQuiz(
            new CreateLessonQuizRequest(lesson.id(), "Old", 10));

        mockMvc.perform(put("/api/quizzes/{id}", created.id())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(
                    new UpdateQuizRequest("New", 20))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.title").value("New"))
            .andExpect(jsonPath("$.timeLimit").value(20));
    }

    @Test
    void update_blankTitle_returns400() throws Exception {
        LessonDto lesson = createLesson();
        QuizDto created = quizService.createLessonQuiz(
            new CreateLessonQuizRequest(lesson.id(), "Keep", null));

        mockMvc.perform(put("/api/quizzes/{id}", created.id())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"   \"}"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void update_missing_returns404() throws Exception {
        mockMvc.perform(put("/api/quizzes/{id}", 999L)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"X\"}"))
            .andExpect(status().isNotFound());
    }

    // ---------- questions ----------

    @Test
    void addQuestion_returns201() throws Exception {
        LessonDto lesson = createLesson();
        QuizDto quiz = quizService.createLessonQuiz(
            new CreateLessonQuizRequest(lesson.id(), "Q", null));
        var body = new CreateQuestionRequest("2+2?", "SINGLE_CHOICE");

        mockMvc.perform(post("/api/quizzes/{id}/questions", quiz.id())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.text").value("2+2?"))
            .andExpect(jsonPath("$.type").value("SINGLE_CHOICE"))
            .andExpect(jsonPath("$.quizId").value(quiz.id()));
    }

    @Test
    void addQuestion_invalidType_returns400() throws Exception {
        LessonDto lesson = createLesson();
        QuizDto quiz = quizService.createLessonQuiz(
            new CreateLessonQuizRequest(lesson.id(), "Q", null));
        String body = "{\"text\":\"Q\",\"type\":\"UNKNOWN\"}";

        mockMvc.perform(post("/api/quizzes/{id}/questions", quiz.id())
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isBadRequest());
    }

    @Test
    void addQuestion_missingQuiz_returns404() throws Exception {
        String body = "{\"text\":\"Q\",\"type\":\"SINGLE_CHOICE\"}";

        mockMvc.perform(post("/api/quizzes/{id}/questions", 999L)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isNotFound());
    }

    @Test
    void addAnswerOption_returns201() throws Exception {
        LessonDto lesson = createLesson();
        QuizDto quiz = quizService.createLessonQuiz(
            new CreateLessonQuizRequest(lesson.id(), "Q", null));
        QuestionDto question = quizService.addQuestion(quiz.id(),
            new CreateQuestionRequest("?", "SINGLE_CHOICE"));
        var body = new CreateAnswerOptionRequest("Yes", true);

        mockMvc.perform(post("/api/quizzes/questions/{questionId}/options", question.id())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.text").value("Yes"))
            .andExpect(jsonPath("$.isCorrect").value(true))
            .andExpect(jsonPath("$.questionId").value(question.id()));
    }

    @Test
    void addAnswerOption_nullIsCorrect_returns400() throws Exception {
        LessonDto lesson = createLesson();
        QuizDto quiz = quizService.createLessonQuiz(
            new CreateLessonQuizRequest(lesson.id(), "Q", null));
        QuestionDto question = quizService.addQuestion(quiz.id(),
            new CreateQuestionRequest("?", "SINGLE_CHOICE"));
        String body = "{\"text\":\"Yes\"}";

        mockMvc.perform(post("/api/quizzes/questions/{questionId}/options", question.id())
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isBadRequest());
    }

    @Test
    void addAnswerOption_missingQuestion_returns404() throws Exception {
        var body = new CreateAnswerOptionRequest("Yes", true);

        mockMvc.perform(post("/api/quizzes/questions/{questionId}/options", 999L)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
            .andExpect(status().isNotFound());
    }

    // ---------- delete ----------

    @Test
    void delete_returns204() throws Exception {
        LessonDto lesson = createLesson();
        QuizDto created = quizService.createLessonQuiz(
            new CreateLessonQuizRequest(lesson.id(), "Del", null));

        mockMvc.perform(delete("/api/quizzes/{id}", created.id()))
            .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/quizzes/{id}", created.id()))
            .andExpect(status().isNotFound());
    }

    @Test
    void deleteQuestion_returns204() throws Exception {
        LessonDto lesson = createLesson();
        QuizDto quiz = quizService.createLessonQuiz(
            new CreateLessonQuizRequest(lesson.id(), "Q", null));
        QuestionDto question = quizService.addQuestion(quiz.id(),
            new CreateQuestionRequest("?", "SINGLE_CHOICE"));

        mockMvc.perform(delete("/api/quizzes/questions/{id}", question.id()))
            .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/quizzes/questions/{id}", question.id()))
            .andExpect(status().isNotFound());
    }

    @Test
    void deleteAnswerOption_returns204() throws Exception {
        LessonDto lesson = createLesson();
        QuizDto quiz = quizService.createLessonQuiz(
            new CreateLessonQuizRequest(lesson.id(), "Q", null));
        QuestionDto question = quizService.addQuestion(quiz.id(),
            new CreateQuestionRequest("?", "SINGLE_CHOICE"));
        AnswerOptionDto option = quizService.addAnswerOption(question.id(),
            new CreateAnswerOptionRequest("Yes", true));

        mockMvc.perform(delete("/api/quizzes/options/{id}", option.id()))
            .andExpect(status().isNoContent());
    }

    @Test
    void delete_missing_returns404() throws Exception {
        mockMvc.perform(delete("/api/quizzes/{id}", 999L))
            .andExpect(status().isNotFound());
    }
}