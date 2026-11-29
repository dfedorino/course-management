package com.dfedorino.coursemanagement.controller;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
import com.dfedorino.coursemanagement.service.CourseService;
import com.dfedorino.coursemanagement.service.LessonService;
import com.dfedorino.coursemanagement.service.ModuleService;
import com.dfedorino.coursemanagement.service.QuizService;
import com.dfedorino.coursemanagement.service.QuizSubmissionService;
import com.dfedorino.coursemanagement.service.UserService;
import java.util.Map;
import java.util.Set;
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
class QuizSubmissionControllerTest {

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
    @Autowired
    QuizSubmissionService quizSubmissionService;
    @Autowired
    UserService userService;

    private QuizDto createQuiz() {
        CourseDto course = courseService.createCourse(
            new CreateCourseRequest("QSC-C", null, null, null, null, null, null));
        ModuleDto module = moduleService.createModule(
            new CreateModuleRequest(course.id(), "M", 1, null));
        LessonDto lesson = lessonService.createLesson(
            new CreateLessonRequest(module.id(), "L", 1, null, null));
        return quizService.createLessonQuiz(new CreateLessonQuizRequest(lesson.id(), "Q", null));
    }

    private UserDto createStudent(String email) {
        return userService.createUser(new CreateUserRequest("S", email, Role.STUDENT));
    }

    // ---------- submit ----------

    @Test
    void submit_returns201() throws Exception {
        QuizDto quiz = createQuiz();
        UserDto student = createStudent("qsc-s1@example.com");
        var body = new SubmitQuizRequest(quiz.id(), student.id(), Map.of());

        mockMvc.perform(post("/api/quiz-submissions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
            .andExpect(status().isCreated())
            .andExpect(header().string("Location", containsString("/api/quiz-submissions/")))
            .andExpect(jsonPath("$.quizId").value(quiz.id()))
            .andExpect(jsonPath("$.studentId").value(student.id()))
            .andExpect(jsonPath("$.score").value(0))
            .andExpect(jsonPath("$.takenAt").exists());
    }

    @Test
    void submit_correctAnswer_score1() throws Exception {
        QuizDto quiz = createQuiz();
        QuestionDto q = quizService.addQuestion(quiz.id(),
            new CreateQuestionRequest("2+2?", "SINGLE_CHOICE"));
        AnswerOptionDto right = quizService.addAnswerOption(q.id(),
            new CreateAnswerOptionRequest("4", true));
        UserDto student = createStudent("qsc-s2@example.com");
        var body = new SubmitQuizRequest(quiz.id(), student.id(),
            Map.of(q.id(), Set.of(right.id())));

        mockMvc.perform(post("/api/quiz-submissions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.score").value(1));
    }

    @Test
    void submit_missingFields_returns400() throws Exception {
        mockMvc.perform(post("/api/quiz-submissions")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value(containsString("quizId")));
    }

    @Test
    void submit_missingQuiz_returns404() throws Exception {
        UserDto student = createStudent("qsc-s3@example.com");
        var body = new SubmitQuizRequest(999L, student.id(), Map.of());

        mockMvc.perform(post("/api/quiz-submissions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
            .andExpect(status().isNotFound());
    }

    @Test
    void submit_questionFromAnotherQuiz_returns409() throws Exception {
        QuizDto quiz1 = createQuiz();
        QuizDto quiz2 = createQuiz();
        QuestionDto q2 = quizService.addQuestion(quiz2.id(),
            new CreateQuestionRequest("?", "SINGLE_CHOICE"));
        AnswerOptionDto opt = quizService.addAnswerOption(q2.id(),
            new CreateAnswerOptionRequest("a", true));
        UserDto student = createStudent("qsc-s4@example.com");
        var body = new SubmitQuizRequest(quiz1.id(), student.id(),
            Map.of(q2.id(), Set.of(opt.id())));

        mockMvc.perform(post("/api/quiz-submissions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.message").value(containsString("does not belong to quiz")));
    }

    // ---------- find ----------

    @Test
    void findById_existing_returns200() throws Exception {
        QuizDto quiz = createQuiz();
        UserDto student = createStudent("qsc-s5@example.com");
        QuizSubmissionDto created = quizSubmissionService.submit(
            new SubmitQuizRequest(quiz.id(), student.id(), Map.of()));

        mockMvc.perform(get("/api/quiz-submissions/{id}", created.id()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(created.id()));
    }

    @Test
    void findById_missing_returns404() throws Exception {
        mockMvc.perform(get("/api/quiz-submissions/{id}", 999L))
            .andExpect(status().isNotFound());
    }

    @Test
    void findByQuiz_returnsList() throws Exception {
        QuizDto quiz = createQuiz();
        UserDto s1 = createStudent("qsc-s6@example.com");
        UserDto s2 = createStudent("qsc-s7@example.com");
        quizSubmissionService.submit(new SubmitQuizRequest(quiz.id(), s1.id(), Map.of()));
        quizSubmissionService.submit(new SubmitQuizRequest(quiz.id(), s2.id(), Map.of()));

        mockMvc.perform(get("/api/quiz-submissions/by-quiz/{quizId}", quiz.id()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[*].studentId",
                containsInAnyOrder(s1.id().intValue(), s2.id().intValue())));
    }

    @Test
    void findByStudent_returnsList() throws Exception {
        QuizDto q1 = createQuiz();
        QuizDto q2 = createQuiz();
        UserDto student = createStudent("qsc-s8@example.com");
        quizSubmissionService.submit(new SubmitQuizRequest(q1.id(), student.id(), Map.of()));
        quizSubmissionService.submit(new SubmitQuizRequest(q2.id(), student.id(), Map.of()));

        mockMvc.perform(get("/api/quiz-submissions/by-student/{studentId}", student.id()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(2));
    }
}