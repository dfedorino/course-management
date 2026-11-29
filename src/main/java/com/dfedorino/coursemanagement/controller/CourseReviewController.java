package com.dfedorino.coursemanagement.controller;

import com.dfedorino.coursemanagement.dto.review.CourseReviewDto;
import com.dfedorino.coursemanagement.dto.review.CreateCourseReviewRequest;
import com.dfedorino.coursemanagement.dto.review.UpdateCourseReviewRequest;
import com.dfedorino.coursemanagement.repository.exception.NotFoundException;
import com.dfedorino.coursemanagement.service.CourseReviewService;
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
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class CourseReviewController {

    private final CourseReviewService courseReviewService;

    @PostMapping
    public ResponseEntity<CourseReviewDto> create(
        @Valid @RequestBody CreateCourseReviewRequest request) {
        CourseReviewDto created = courseReviewService.createReview(request);
        return ResponseEntity.created(URI.create("/api/reviews/" + created.id())).body(created);
    }

    @GetMapping("/{id}")
    public CourseReviewDto findById(@PathVariable Long id) {
        return courseReviewService.findReviewById(id)
            .orElseThrow(() -> new NotFoundException("Review not found: " + id));
    }

    @GetMapping("/by-course/{courseId}")
    public List<CourseReviewDto> findByCourse(@PathVariable Long courseId) {
        return courseReviewService.findReviewsByCourseId(courseId);
    }

    @GetMapping("/by-student/{studentId}")
    public List<CourseReviewDto> findByStudent(@PathVariable Long studentId) {
        return courseReviewService.findReviewsByStudentId(studentId);
    }

    @PutMapping("/{id}")
    public CourseReviewDto update(@PathVariable Long id,
        @Valid @RequestBody UpdateCourseReviewRequest request) {
        return courseReviewService.updateReview(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        courseReviewService.deleteReview(id);
        return ResponseEntity.noContent().build();
    }
}