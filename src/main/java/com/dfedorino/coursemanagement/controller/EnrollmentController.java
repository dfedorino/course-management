package com.dfedorino.coursemanagement.controller;

import com.dfedorino.coursemanagement.dto.enrollment.CreateEnrollmentRequest;
import com.dfedorino.coursemanagement.dto.enrollment.EnrollmentDto;
import com.dfedorino.coursemanagement.repository.exception.NotFoundException;
import com.dfedorino.coursemanagement.service.EnrollmentService;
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
@RequestMapping("/api/enrollments")
@RequiredArgsConstructor
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    @PostMapping
    public ResponseEntity<EnrollmentDto> enroll(@Valid @RequestBody CreateEnrollmentRequest request) {
        EnrollmentDto created = enrollmentService.enrollStudent(request.studentId(), request.courseId());
        return ResponseEntity.created(URI.create("/api/enrollments/" + created.id())).body(created);
    }

    @GetMapping("/{id}")
    public EnrollmentDto findById(@PathVariable Long id) {
        return enrollmentService.findEnrollmentById(id)
            .orElseThrow(() -> new NotFoundException("Enrollment not found: " + id));
    }

    @GetMapping("/by-student/{studentId}")
    public List<EnrollmentDto> findByStudent(@PathVariable Long studentId) {
        return enrollmentService.findEnrollmentsByStudentId(studentId);
    }

    @GetMapping("/by-course/{courseId}")
    public List<EnrollmentDto> findByCourse(@PathVariable Long courseId) {
        return enrollmentService.findEnrollmentsByCourseId(courseId);
    }

    @PostMapping("/{id}/complete")
    public EnrollmentDto complete(@PathVariable Long id) {
        return enrollmentService.completeEnrollment(id);
    }

    @PostMapping("/{id}/cancel")
    public EnrollmentDto cancel(@PathVariable Long id) {
        return enrollmentService.cancelEnrollment(id);
    }
}