package com.dfedorino.coursemanagement.controller;

import com.dfedorino.coursemanagement.dto.course.CourseDto;
import com.dfedorino.coursemanagement.dto.course.CreateCourseRequest;
import com.dfedorino.coursemanagement.dto.course.ReplaceCourseCategoryRequest;
import com.dfedorino.coursemanagement.dto.course.ReplaceCourseTagsRequest;
import com.dfedorino.coursemanagement.dto.course.ReplaceCourseTeacherRequest;
import com.dfedorino.coursemanagement.dto.course.UpdateCourseRequest;
import com.dfedorino.coursemanagement.repository.exception.NotFoundException;
import com.dfedorino.coursemanagement.service.CourseService;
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
@RequestMapping("/api/courses")
@RequiredArgsConstructor
public class CourseController {

    private final CourseService courseService;

    @GetMapping
    public List<CourseDto> findAll() {
        return courseService.findAllCourses();
    }

    @GetMapping("/{id}")
    public CourseDto findById(@PathVariable Long id) {
        return courseService.findCourseById(id)
            .orElseThrow(() -> new NotFoundException("Course not found: " + id));
    }

    @PostMapping
    public ResponseEntity<CourseDto> create(@Valid @RequestBody CreateCourseRequest request) {
        CourseDto created = courseService.createCourse(request);
        return ResponseEntity.created(URI.create("/api/courses/" + created.id())).body(created);
    }

    @PutMapping("/{id}")
    public CourseDto update(@PathVariable Long id, @Valid @RequestBody UpdateCourseRequest request) {
        return courseService.updateCourse(id, request);
    }

    @PutMapping("/{id}/category")
    public CourseDto replaceCategory(@PathVariable Long id,
        @RequestBody ReplaceCourseCategoryRequest request) {
        return courseService.replaceCourseCategory(id, request.categoryId());
    }

    @PutMapping("/{id}/teacher")
    public CourseDto replaceTeacher(@PathVariable Long id,
        @RequestBody ReplaceCourseTeacherRequest request) {
        return courseService.replaceCourseTeacher(id, request.teacherId());
    }

    @PutMapping("/{id}/tags")
    public CourseDto replaceTags(@PathVariable Long id,
        @RequestBody ReplaceCourseTagsRequest request) {
        return courseService.replaceCourseTags(id, request.tagIds());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        courseService.deleteCourse(id);
        return ResponseEntity.noContent().build();
    }
}