package com.dfedorino.coursemanagement.service;

import com.dfedorino.coursemanagement.domain.quiz.AnswerOptionEntity;
import com.dfedorino.coursemanagement.domain.quiz.QuestionEntity;
import com.dfedorino.coursemanagement.domain.quiz.QuestionType;
import com.dfedorino.coursemanagement.domain.quiz.QuizEntity;
import com.dfedorino.coursemanagement.domain.quiz.QuizSubmissionEntity;
import com.dfedorino.coursemanagement.domain.user.UserEntity;
import com.dfedorino.coursemanagement.dto.quiz.QuizSubmissionDto;
import com.dfedorino.coursemanagement.dto.quiz.SubmitQuizRequest;
import com.dfedorino.coursemanagement.mapper.QuizSubmissionMapper;
import com.dfedorino.coursemanagement.repository.QuestionRepository;
import com.dfedorino.coursemanagement.repository.QuizRepository;
import com.dfedorino.coursemanagement.repository.QuizSubmissionRepository;
import com.dfedorino.coursemanagement.repository.UserRepository;
import com.dfedorino.coursemanagement.repository.exception.NotFoundException;
import com.dfedorino.coursemanagement.service.exception.BusinessRuleException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class QuizSubmissionService {

    private final QuizSubmissionRepository quizSubmissionRepository;
    private final QuizRepository quizRepository;
    private final QuestionRepository questionRepository;
    private final UserRepository userRepository;
    private final QuizSubmissionMapper quizSubmissionMapper;

    @Transactional
    public QuizSubmissionDto submit(SubmitQuizRequest request) {
        UserEntity student = userRepository.findById(request.studentId())
            .orElseThrow(() -> new NotFoundException("Student not found: " + request.studentId()));
        QuizEntity quiz = quizRepository.findById(request.quizId())
            .orElseThrow(() -> new NotFoundException("Quiz not found: " + request.quizId()));

        List<QuestionEntity> questions = questionRepository.findAllByQuizId(quiz.getId());
        Map<Long, Set<Long>> answers = request.answers() == null ? Map.of() : request.answers();

        int score = calculateScore(questions, answers, quiz.getId());

        QuizSubmissionEntity submission = new QuizSubmissionEntity();
        submission.setQuiz(quiz);
        submission.setStudent(student);
        submission.setScore(score);
        submission.setTakenAt(LocalDateTime.now());

        quiz.getQuizSubmissions().add(submission);

        return quizSubmissionMapper.toDto(quizSubmissionRepository.save(submission));
    }

    @Transactional(readOnly = true)
    public Optional<QuizSubmissionDto> findSubmissionById(Long id) {
        return quizSubmissionRepository.findById(id).map(quizSubmissionMapper::toDto);
    }

    @Transactional(readOnly = true)
    public List<QuizSubmissionDto> findSubmissionsByQuizId(Long quizId) {
        return quizSubmissionRepository.findAllByQuizIdAndStudentDeletedAtIsNull(quizId).stream()
            .map(quizSubmissionMapper::toDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<QuizSubmissionDto> findSubmissionsByStudentId(Long studentId) {
        return quizSubmissionRepository.findAllByStudentIdAndStudentDeletedAtIsNull(studentId)
            .stream()
            .map(quizSubmissionMapper::toDto)
            .toList();
    }

    private int calculateScore(List<QuestionEntity> questions, Map<Long, Set<Long>> answers, Long quizId) {
        Set<Long> quizQuestionIds = questions.stream()
            .map(QuestionEntity::getId)
            .collect(Collectors.toSet());

        for (Long answeredId : answers.keySet()) {
            if (!quizQuestionIds.contains(answeredId)) {
                throw new BusinessRuleException(
                    "Question " + answeredId + " does not belong to quiz " + quizId);
            }
        }

        int correct = 0;
        for (QuestionEntity question : questions) {
            Set<Long> submitted = answers.getOrDefault(question.getId(), Set.of());

            Set<Long> validOptionIds = question.getAnswerOptions().stream()
                .map(AnswerOptionEntity::getId)
                .collect(Collectors.toSet());
            if (!validOptionIds.containsAll(submitted)) {
                throw new BusinessRuleException(
                    "Answer contains option that does not belong to question " + question.getId());
            }

            if (question.getType() == QuestionType.SINGLE_CHOICE && submitted.size() > 1) {
                throw new BusinessRuleException(
                    "SINGLE_CHOICE question " + question.getId() + " accepts at most 1 option");
            }

            // Не ответил — не засчитываем, независимо от правильных вариантов
            if (submitted.isEmpty()) {
                continue;
            }

            Set<Long> correctOptions = question.getAnswerOptions().stream()
                .filter(AnswerOptionEntity::getIsCorrect)
                .map(AnswerOptionEntity::getId)
                .collect(Collectors.toSet());

            if (submitted.equals(correctOptions)) {
                correct++;
            }
        }
        return correct;
    }
}