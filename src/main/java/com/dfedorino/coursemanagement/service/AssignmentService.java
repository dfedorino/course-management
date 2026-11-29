package com.dfedorino.coursemanagement.service;

import com.dfedorino.coursemanagement.domain.assignment.AssignmentEntity;
import com.dfedorino.coursemanagement.domain.module.LessonEntity;
import com.dfedorino.coursemanagement.dto.assignment.AssignmentDto;
import com.dfedorino.coursemanagement.dto.assignment.CreateAssignmentRequest;
import com.dfedorino.coursemanagement.dto.assignment.UpdateAssignmentRequest;
import com.dfedorino.coursemanagement.repository.exception.NotFoundException;
import com.dfedorino.coursemanagement.mapper.AssignmentMapper;
import com.dfedorino.coursemanagement.repository.AssignmentRepository;
import com.dfedorino.coursemanagement.repository.LessonRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AssignmentService {

    private final AssignmentRepository assignmentRepository;
    private final LessonRepository lessonRepository;
    private final AssignmentMapper assignmentMapper;

    @Transactional
    public AssignmentDto createAssignment(CreateAssignmentRequest request) {
        LessonEntity lesson = lessonRepository.findById(request.lessonId())
            .orElseThrow(() -> new NotFoundException("Lesson not found: " + request.lessonId()));
        AssignmentEntity assignment = assignmentMapper.toEntity(request);
        assignment.setLesson(lesson);
        lesson.getAssignments().add(assignment);
        return assignmentMapper.toDto(assignmentRepository.save(assignment));
    }

    @Transactional(readOnly = true)
    public Optional<AssignmentDto> findAssignmentById(Long id) {
        return assignmentRepository.findById(id).map(assignmentMapper::toDto);
    }

    @Transactional(readOnly = true)
    public List<AssignmentDto> findAssignmentsByLessonId(Long lessonId) {
        return assignmentRepository.findAllByLessonId(lessonId).stream()
            .map(assignmentMapper::toDto)
            .toList();
    }

    @Transactional
    public AssignmentDto updateAssignment(Long id, UpdateAssignmentRequest request) {
        AssignmentEntity assignment = findAssignmentEntity(id);
        assignmentMapper.updateEntity(request, assignment);
        return assignmentMapper.toDto(assignment);
    }

    @Transactional
    public void deleteAssignment(Long id) {
        AssignmentEntity assignment = findAssignmentEntity(id);
        LessonEntity lesson = assignment.getLesson();
        lesson.getAssignments().remove(assignment);
        assignmentRepository.delete(assignment);
    }

    private AssignmentEntity findAssignmentEntity(Long id) {
        return assignmentRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Assignment not found: " + id));
    }
}