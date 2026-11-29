package com.dfedorino.coursemanagement.controller;

import com.dfedorino.coursemanagement.dto.quiz.AnswerOptionDto;
import com.dfedorino.coursemanagement.dto.quiz.CreateAnswerOptionRequest;
import com.dfedorino.coursemanagement.dto.quiz.CreateCourseQuizRequest;
import com.dfedorino.coursemanagement.dto.quiz.CreateLessonQuizRequest;
import com.dfedorino.coursemanagement.dto.quiz.CreateModuleQuizRequest;
import com.dfedorino.coursemanagement.dto.quiz.CreateQuestionRequest;
import com.dfedorino.coursemanagement.dto.quiz.QuestionDto;
import com.dfedorino.coursemanagement.dto.quiz.QuizDto;
import com.dfedorino.coursemanagement.dto.quiz.UpdateQuizRequest;
import com.dfedorino.coursemanagement.repository.exception.NotFoundException;
import com.dfedorino.coursemanagement.service.QuizService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/quizzes")
@RequiredArgsConstructor
public class QuizController {

    private final QuizService quizService;

    // ---------- create ----------

    @PostMapping("/lesson")
    public ResponseEntity<QuizDto> createLessonQuiz(
        @Valid @RequestBody CreateLessonQuizRequest request) {
        QuizDto created = quizService.createLessonQuiz(request);
        return ResponseEntity.created(URI.create("/api/quizzes/" + created.id())).body(created);
    }

    @PostMapping("/module")
    public ResponseEntity<QuizDto> createModuleQuiz(
        @Valid @RequestBody CreateModuleQuizRequest request) {
        QuizDto created = quizService.createModuleQuiz(request);
        return ResponseEntity.created(URI.create("/api/quizzes/" + created.id())).body(created);
    }

    @PostMapping("/course")
    public ResponseEntity<QuizDto> createCourseQuiz(
        @Valid @RequestBody CreateCourseQuizRequest request) {
        QuizDto created = quizService.createCourseQuiz(request);
        return ResponseEntity.created(URI.create("/api/quizzes/" + created.id())).body(created);
    }

    // ---------- read ----------

    @GetMapping("/{id}")
    public QuizDto findById(@PathVariable Long id) {
        return quizService.findQuizById(id)
            .orElseThrow(() -> new NotFoundException("Quiz not found: " + id));
    }

    @GetMapping("/{id}/questions")
    public List<QuestionDto> findQuestions(@PathVariable Long id) {
        return quizService.findQuestionsByQuizId(id);
    }

    @GetMapping("/questions/{id}")
    public QuestionDto findQuestionById(@PathVariable Long id) {
        return quizService.findQuestionById(id)
            .orElseThrow(() -> new NotFoundException("Question not found: " + id));
    }

    // ---------- update ----------

    @PutMapping("/{id}")
    public QuizDto update(@PathVariable Long id, @Valid @RequestBody UpdateQuizRequest request) {
        return quizService.updateQuiz(id, request);
    }

    // ---------- questions ----------

    @PostMapping("/{id}/questions")
    public ResponseEntity<QuestionDto> addQuestion(@PathVariable Long id,
        @Valid @RequestBody CreateQuestionRequest request) {
        QuestionDto created = quizService.addQuestion(id, request);
        return ResponseEntity.created(URI.create("/api/quizzes/questions/" + created.id()))
            .body(created);
    }

    @PostMapping("/questions/{questionId}/options")
    public ResponseEntity<AnswerOptionDto> addAnswerOption(
        @PathVariable Long questionId,
        @Valid @RequestBody CreateAnswerOptionRequest request) {
        AnswerOptionDto created = quizService.addAnswerOption(questionId, request);
        return ResponseEntity.created(URI.create("/api/quizzes/options/" + created.id()))
            .body(created);
    }

    // ---------- delete ----------

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        quizService.deleteQuiz(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/questions/{id}")
    public ResponseEntity<Void> deleteQuestion(@PathVariable Long id) {
        quizService.deleteQuestion(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/options/{id}")
    public ResponseEntity<Void> deleteAnswerOption(@PathVariable Long id) {
        quizService.deleteAnswerOption(id);
        return ResponseEntity.noContent().build();
    }
}