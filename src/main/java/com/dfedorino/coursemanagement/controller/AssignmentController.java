package com.dfedorino.coursemanagement.controller;

import com.dfedorino.coursemanagement.dto.assignment.AssignmentDto;
import com.dfedorino.coursemanagement.dto.assignment.CreateAssignmentRequest;
import com.dfedorino.coursemanagement.dto.assignment.UpdateAssignmentRequest;
import com.dfedorino.coursemanagement.repository.exception.NotFoundException;
import com.dfedorino.coursemanagement.service.AssignmentService;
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
@RequestMapping("/api/assignments")
@RequiredArgsConstructor
public class AssignmentController {

    private final AssignmentService assignmentService;

    @GetMapping("/{id}")
    public AssignmentDto findById(@PathVariable Long id) {
        return assignmentService.findAssignmentById(id)
            .orElseThrow(() -> new NotFoundException("Assignment not found: " + id));
    }

    @GetMapping("/by-lesson/{lessonId}")
    public List<AssignmentDto> findByLesson(@PathVariable Long lessonId) {
        return assignmentService.findAssignmentsByLessonId(lessonId);
    }

    @PostMapping
    public ResponseEntity<AssignmentDto> create(@Valid @RequestBody CreateAssignmentRequest request) {
        AssignmentDto created = assignmentService.createAssignment(request);
        return ResponseEntity.created(URI.create("/api/assignments/" + created.id())).body(created);
    }

    @PutMapping("/{id}")
    public AssignmentDto update(@PathVariable Long id,
        @Valid @RequestBody UpdateAssignmentRequest request) {
        return assignmentService.updateAssignment(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        assignmentService.deleteAssignment(id);
        return ResponseEntity.noContent().build();
    }
}