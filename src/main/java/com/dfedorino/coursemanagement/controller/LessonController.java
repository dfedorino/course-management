package com.dfedorino.coursemanagement.controller;

import com.dfedorino.coursemanagement.dto.lesson.CreateLessonRequest;
import com.dfedorino.coursemanagement.dto.lesson.LessonDto;
import com.dfedorino.coursemanagement.dto.lesson.UpdateLessonRequest;
import com.dfedorino.coursemanagement.repository.exception.NotFoundException;
import com.dfedorino.coursemanagement.service.LessonService;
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
@RequestMapping("/api/lessons")
@RequiredArgsConstructor
public class LessonController {

    private final LessonService lessonService;

    @GetMapping("/{id}")
    public LessonDto findById(@PathVariable Long id) {
        return lessonService.findLessonById(id)
            .orElseThrow(() -> new NotFoundException("Lesson not found: " + id));
    }

    @GetMapping("/by-module/{moduleId}")
    public List<LessonDto> findByModule(@PathVariable Long moduleId) {
        return lessonService.findLessonsByModuleId(moduleId);
    }

    @PostMapping
    public ResponseEntity<LessonDto> create(@Valid @RequestBody CreateLessonRequest request) {
        LessonDto created = lessonService.createLesson(request);
        return ResponseEntity.created(URI.create("/api/lessons/" + created.id())).body(created);
    }

    @PutMapping("/{id}")
    public LessonDto update(@PathVariable Long id, @Valid @RequestBody UpdateLessonRequest request) {
        return lessonService.updateLesson(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        lessonService.deleteLesson(id);
        return ResponseEntity.noContent().build();
    }
}