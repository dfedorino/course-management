package com.dfedorino.coursemanagement.controller;

import com.dfedorino.coursemanagement.dto.quiz.QuizSubmissionDto;
import com.dfedorino.coursemanagement.dto.quiz.SubmitQuizRequest;
import com.dfedorino.coursemanagement.repository.exception.NotFoundException;
import com.dfedorino.coursemanagement.service.QuizSubmissionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/quiz-submissions")
@RequiredArgsConstructor
public class QuizSubmissionController {

    private final QuizSubmissionService quizSubmissionService;

    @PostMapping
    public ResponseEntity<QuizSubmissionDto> submit(@Valid @RequestBody SubmitQuizRequest request) {
        QuizSubmissionDto created = quizSubmissionService.submit(request);
        return ResponseEntity.created(URI.create("/api/quiz-submissions/" + created.id()))
            .body(created);
    }

    @GetMapping("/{id}")
    public QuizSubmissionDto findById(@PathVariable Long id) {
        return quizSubmissionService.findSubmissionById(id)
            .orElseThrow(() -> new NotFoundException("Quiz submission not found: " + id));
    }

    @GetMapping("/by-quiz/{quizId}")
    public List<QuizSubmissionDto> findByQuiz(@PathVariable Long quizId) {
        return quizSubmissionService.findSubmissionsByQuizId(quizId);
    }

    @GetMapping("/by-student/{studentId}")
    public List<QuizSubmissionDto> findByStudent(@PathVariable Long studentId) {
        return quizSubmissionService.findSubmissionsByStudentId(studentId);
    }
}