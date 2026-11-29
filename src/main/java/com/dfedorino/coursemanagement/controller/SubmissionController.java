package com.dfedorino.coursemanagement.controller;

import com.dfedorino.coursemanagement.dto.assignment.CreateSubmissionRequest;
import com.dfedorino.coursemanagement.dto.assignment.GradeSubmissionRequest;
import com.dfedorino.coursemanagement.dto.assignment.SubmissionDto;
import com.dfedorino.coursemanagement.dto.assignment.UpdateSubmissionContentRequest;
import com.dfedorino.coursemanagement.repository.exception.NotFoundException;
import com.dfedorino.coursemanagement.service.SubmissionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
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
@RequestMapping("/api/submissions")
@RequiredArgsConstructor
public class SubmissionController {

    private final SubmissionService submissionService;

    @PostMapping
    public ResponseEntity<SubmissionDto> submit(@Valid @RequestBody CreateSubmissionRequest request) {
        SubmissionDto created = submissionService.submit(request);
        return ResponseEntity.created(URI.create("/api/submissions/" + created.id())).body(created);
    }

    @GetMapping("/{id}")
    public SubmissionDto findById(@PathVariable Long id) {
        return submissionService.findSubmissionById(id)
            .orElseThrow(() -> new NotFoundException("Submission not found: " + id));
    }

    @GetMapping("/by-assignment/{assignmentId}")
    public List<SubmissionDto> findByAssignment(@PathVariable Long assignmentId) {
        return submissionService.findSubmissionsByAssignmentId(assignmentId);
    }

    @GetMapping("/by-student/{studentId}")
    public List<SubmissionDto> findByStudent(@PathVariable Long studentId) {
        return submissionService.findSubmissionsByStudentId(studentId);
    }

    @PutMapping("/{id}/content")
    public SubmissionDto updateContent(@PathVariable Long id,
        @Valid @RequestBody UpdateSubmissionContentRequest request) {
        return submissionService.updateSubmissionContent(id, request);
    }

    @PostMapping("/{id}/grade")
    public SubmissionDto grade(@PathVariable Long id,
        @Valid @RequestBody GradeSubmissionRequest request) {
        return submissionService.gradeSubmission(id, request);
    }
}