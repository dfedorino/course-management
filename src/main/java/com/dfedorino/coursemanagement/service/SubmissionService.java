package com.dfedorino.coursemanagement.service;

import com.dfedorino.coursemanagement.domain.assignment.AssignmentEntity;
import com.dfedorino.coursemanagement.domain.assignment.SubmissionEntity;
import com.dfedorino.coursemanagement.domain.user.Role;
import com.dfedorino.coursemanagement.domain.user.UserEntity;
import com.dfedorino.coursemanagement.dto.assignment.CreateSubmissionRequest;
import com.dfedorino.coursemanagement.dto.assignment.GradeSubmissionRequest;
import com.dfedorino.coursemanagement.dto.assignment.SubmissionDto;
import com.dfedorino.coursemanagement.dto.assignment.UpdateSubmissionContentRequest;
import com.dfedorino.coursemanagement.service.exception.BusinessRuleException;
import com.dfedorino.coursemanagement.repository.exception.NotFoundException;
import com.dfedorino.coursemanagement.mapper.SubmissionMapper;
import com.dfedorino.coursemanagement.repository.AssignmentRepository;
import com.dfedorino.coursemanagement.repository.SubmissionRepository;
import com.dfedorino.coursemanagement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SubmissionService {

    private final SubmissionRepository submissionRepository;
    private final AssignmentRepository assignmentRepository;
    private final UserRepository userRepository;
    private final SubmissionMapper submissionMapper;

    @Transactional
    public SubmissionDto submit(CreateSubmissionRequest request) {
        UserEntity student = userRepository.findById(request.studentId())
            .orElseThrow(() -> new NotFoundException("Student not found: " + request.studentId()));
        if (student.getDeletedAt() != null) {
            throw new BusinessRuleException("Student " + request.studentId() + " is deleted");
        }
        if (student.getRole() != Role.STUDENT) {
            throw new BusinessRuleException("User " + request.studentId() + " is not a student");
        }

        AssignmentEntity assignment = assignmentRepository.findById(request.assignmentId())
            .orElseThrow(() -> new NotFoundException("Assignment not found: " + request.assignmentId()));

        if (assignment.getDueDate() != null && LocalDateTime.now().isAfter(assignment.getDueDate())) {
            throw new BusinessRuleException("Assignment deadline passed: " + assignment.getDueDate());
        }

        if (submissionRepository.existsByStudentIdAndAssignmentId(student.getId(), assignment.getId())) {
            throw new BusinessRuleException(
                "Student " + student.getId() + " already submitted assignment " + assignment.getId());
        }

        SubmissionEntity submission = new SubmissionEntity();
        submission.setStudent(student);
        submission.setAssignment(assignment);
        submission.setContent(request.content());
        submission.setSubmittedAt(LocalDateTime.now());
        return submissionMapper.toDto(submissionRepository.save(submission));
    }

    @Transactional(readOnly = true)
    public Optional<SubmissionDto> findSubmissionById(Long id) {
        return submissionRepository.findById(id).map(submissionMapper::toDto);
    }

    @Transactional(readOnly = true)
    public List<SubmissionDto> findSubmissionsByAssignmentId(Long assignmentId) {
        return submissionRepository.findAllByAssignmentIdAndStudentDeletedAtIsNull(assignmentId).stream()
            .map(submissionMapper::toDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<SubmissionDto> findSubmissionsByStudentId(Long studentId) {
        return submissionRepository.findAllByStudentIdAndStudentDeletedAtIsNull(studentId).stream()
            .map(submissionMapper::toDto)
            .toList();
    }

    @Transactional
    public SubmissionDto updateSubmissionContent(Long id, UpdateSubmissionContentRequest request) {
        SubmissionEntity submission = findSubmissionEntity(id);
        submission.setContent(request.content());
        return submissionMapper.toDto(submission);
    }

    @Transactional
    public SubmissionDto gradeSubmission(Long id, GradeSubmissionRequest request) {
        UserEntity grader = userRepository.findById(request.graderId())
            .orElseThrow(() -> new NotFoundException("Grader not found: " + request.graderId()));
        if (grader.getDeletedAt() != null) {
            throw new BusinessRuleException("Grader " + request.graderId() + " is deleted");
        }
        if (grader.getRole() != Role.TEACHER) {
            throw new BusinessRuleException("User " + request.graderId() + " is not a teacher");
        }

        SubmissionEntity submission = findSubmissionEntity(id);
        Integer maxScore = submission.getAssignment().getMaxScore();

        if (request.score() < 0) {
            throw new BusinessRuleException("Score must be >= 0");
        }
        if (maxScore != null && request.score() > maxScore) {
            throw new BusinessRuleException("Score " + request.score() + " exceeds max score " + maxScore);
        }

        submission.setScore(request.score());
        submission.setFeedback(request.feedback());
        return submissionMapper.toDto(submission);
    }

    private SubmissionEntity findSubmissionEntity(Long id) {
        return submissionRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Submission not found: " + id));
    }
}