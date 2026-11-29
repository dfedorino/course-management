package com.dfedorino.coursemanagement.service;

import com.dfedorino.coursemanagement.domain.course.CourseEntity;
import com.dfedorino.coursemanagement.domain.module.LessonEntity;
import com.dfedorino.coursemanagement.domain.module.ModuleEntity;
import com.dfedorino.coursemanagement.domain.quiz.AnswerOptionEntity;
import com.dfedorino.coursemanagement.domain.quiz.CourseQuizEntity;
import com.dfedorino.coursemanagement.domain.quiz.LessonQuizEntity;
import com.dfedorino.coursemanagement.domain.quiz.ModuleQuizEntity;
import com.dfedorino.coursemanagement.domain.quiz.QuestionEntity;
import com.dfedorino.coursemanagement.domain.quiz.QuestionType;
import com.dfedorino.coursemanagement.domain.quiz.QuizEntity;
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
import com.dfedorino.coursemanagement.mapper.AnswerOptionMapper;
import com.dfedorino.coursemanagement.mapper.QuestionMapper;
import com.dfedorino.coursemanagement.mapper.QuizMapper;
import com.dfedorino.coursemanagement.repository.AnswerOptionRepository;
import com.dfedorino.coursemanagement.repository.CourseRepository;
import com.dfedorino.coursemanagement.repository.LessonRepository;
import com.dfedorino.coursemanagement.repository.ModuleRepository;
import com.dfedorino.coursemanagement.repository.QuestionRepository;
import com.dfedorino.coursemanagement.repository.QuizRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class QuizService {

    private final QuizRepository quizRepository;
    private final QuestionRepository questionRepository;
    private final AnswerOptionRepository answerOptionRepository;
    private final LessonRepository lessonRepository;
    private final ModuleRepository moduleRepository;
    private final CourseRepository courseRepository;
    private final QuizMapper quizMapper;
    private final QuestionMapper questionMapper;
    private final AnswerOptionMapper answerOptionMapper;

    // ---------- create ----------

    @Transactional
    public QuizDto createLessonQuiz(CreateLessonQuizRequest request) {
        LessonEntity lesson = lessonRepository.findById(request.lessonId())
            .orElseThrow(() -> new NotFoundException("Lesson not found: " + request.lessonId()));
        LessonQuizEntity quiz = new LessonQuizEntity(request.title(), request.timeLimit(), lesson);
        return quizMapper.toDto(quizRepository.save(quiz));
    }

    @Transactional
    public QuizDto createModuleQuiz(CreateModuleQuizRequest request) {
        ModuleEntity module = moduleRepository.findById(request.moduleId())
            .orElseThrow(() -> new NotFoundException("Module not found: " + request.moduleId()));
        ModuleQuizEntity quiz = new ModuleQuizEntity(request.title(), request.timeLimit(), module);
        return quizMapper.toDto(quizRepository.save(quiz));
    }

    @Transactional
    public QuizDto createCourseQuiz(CreateCourseQuizRequest request) {
        CourseEntity course = courseRepository.findById(request.courseId())
            .orElseThrow(() -> new NotFoundException("Course not found: " + request.courseId()));
        CourseQuizEntity quiz = new CourseQuizEntity(request.title(), request.timeLimit(), course);
        return quizMapper.toDto(quizRepository.save(quiz));
    }

    // ---------- read ----------

    @Transactional(readOnly = true)
    public Optional<QuizDto> findQuizById(Long id) {
        return quizRepository.findById(id).map(quizMapper::toDto);
    }

    @Transactional(readOnly = true)
    public List<QuestionDto> findQuestionsByQuizId(Long quizId) {
        if (!quizRepository.existsById(quizId)) {
            throw new NotFoundException("Quiz not found: " + quizId);
        }
        return questionRepository.findAllByQuizId(quizId).stream()
            .map(questionMapper::toDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public Optional<QuestionDto> findQuestionById(Long id) {
        return questionRepository.findById(id).map(questionMapper::toDto);
    }

    // ---------- update ----------

    @Transactional
    public QuizDto updateQuiz(Long id, UpdateQuizRequest request) {
        QuizEntity quiz = findQuizEntity(id);
        if (request.title() != null) quiz.setTitle(request.title());
        if (request.timeLimit() != null) quiz.setTimeLimit(request.timeLimit());
        return quizMapper.toDto(quiz);
    }

    // ---------- delete ----------

    @Transactional
    public void deleteQuiz(Long id) {
        QuizEntity quiz = findQuizEntity(id);
        switch (quiz) {
            case LessonQuizEntity lq -> lq.getLesson().setQuiz(null);
            case ModuleQuizEntity mq -> mq.getModule().setQuiz(null);
            case CourseQuizEntity cq -> cq.getCourse().setQuiz(null);
            default -> throw new IllegalStateException("Unknown quiz type: " + quiz.getClass());
        }
        quizRepository.delete(quiz);
    }

    @Transactional
    public void deleteQuestion(Long questionId) {
        QuestionEntity question = questionRepository.findById(questionId)
            .orElseThrow(() -> new NotFoundException("Question not found: " + questionId));
        question.getQuiz().getQuestions().remove(question);
        questionRepository.delete(question);
    }

    @Transactional
    public void deleteAnswerOption(Long answerOptionId) {
        AnswerOptionEntity option = answerOptionRepository.findById(answerOptionId)
            .orElseThrow(() -> new NotFoundException("Answer option not found: " + answerOptionId));
        option.getQuestion().getAnswerOptions().remove(option);
    }

    // ---------- questions ----------

    @Transactional
    public QuestionDto addQuestion(Long quizId, CreateQuestionRequest request) {
        QuizEntity quiz = findQuizEntity(quizId);
        QuestionType type = parseQuestionType(request.type());

        QuestionEntity question = questionMapper.toEntity(request);
        question.setType(type);
        question.setQuiz(quiz);

        quiz.getQuestions().add(question);

        return questionMapper.toDto(questionRepository.save(question));
    }

    @Transactional
    public AnswerOptionDto addAnswerOption(Long questionId, CreateAnswerOptionRequest request) {
        QuestionEntity question = questionRepository.findById(questionId)
            .orElseThrow(() -> new NotFoundException("Question not found: " + questionId));

        AnswerOptionEntity option = answerOptionMapper.toEntity(request);
        option.setQuestion(question);

        question.getAnswerOptions().add(option);

        return answerOptionMapper.toDto(answerOptionRepository.save(option));
    }

    private QuizEntity findQuizEntity(Long id) {
        return quizRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Quiz not found: " + id));
    }

    private QuestionType parseQuestionType(String type) {
        try {
            return QuestionType.valueOf(type);
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new BusinessRuleException("Invalid question type: " + type);
        }
    }
}