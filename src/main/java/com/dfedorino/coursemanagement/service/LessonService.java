package com.dfedorino.coursemanagement.service;

import com.dfedorino.coursemanagement.domain.module.LessonEntity;
import com.dfedorino.coursemanagement.domain.module.ModuleEntity;
import com.dfedorino.coursemanagement.dto.lesson.CreateLessonRequest;
import com.dfedorino.coursemanagement.dto.lesson.LessonDto;
import com.dfedorino.coursemanagement.dto.lesson.UpdateLessonRequest;
import com.dfedorino.coursemanagement.repository.exception.NotFoundException;
import com.dfedorino.coursemanagement.mapper.LessonMapper;
import com.dfedorino.coursemanagement.repository.LessonRepository;
import com.dfedorino.coursemanagement.repository.ModuleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class LessonService {

    private final LessonRepository lessonRepository;
    private final ModuleRepository moduleRepository;
    private final LessonMapper lessonMapper;

    @Transactional
    public LessonDto createLesson(CreateLessonRequest request) {
        ModuleEntity module = moduleRepository.findById(request.moduleId())
            .orElseThrow(() -> new NotFoundException("Module not found: " + request.moduleId()));
        LessonEntity lesson = lessonMapper.toEntity(request);
        lesson.setModule(module);
        module.getLessons().add(lesson);
        return lessonMapper.toDto(lessonRepository.save(lesson));
    }

    @Transactional(readOnly = true)
    public Optional<LessonDto> findLessonById(Long id) {
        return lessonRepository.findById(id)
            .map(lessonMapper::toDto);
    }

    @Transactional(readOnly = true)
    public List<LessonDto> findLessonsByModuleId(Long moduleId) {
        return lessonRepository.findAllByModuleIdOrderByOrderIndexAsc(moduleId)
            .stream()
            .map(lessonMapper::toDto)
            .toList();
    }

    @Transactional
    public LessonDto updateLesson(Long id, UpdateLessonRequest request) {
        LessonEntity lesson = findLessonEntity(id);
        lessonMapper.updateEntity(request, lesson);
        return lessonMapper.toDto(lesson);
    }

    @Transactional
    public void deleteLesson(Long id) {
        LessonEntity lesson = findLessonEntity(id);
        ModuleEntity module = lesson.getModule();
        module.getLessons().remove(lesson);
        lessonRepository.delete(lesson);
    }

    private LessonEntity findLessonEntity(Long id) {
        return lessonRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Lesson not found: " + id));
    }
}