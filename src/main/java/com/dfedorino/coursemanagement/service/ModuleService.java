package com.dfedorino.coursemanagement.service;

import com.dfedorino.coursemanagement.domain.course.CourseEntity;
import com.dfedorino.coursemanagement.domain.module.ModuleEntity;
import com.dfedorino.coursemanagement.dto.module.CreateModuleRequest;
import com.dfedorino.coursemanagement.dto.module.ModuleDto;
import com.dfedorino.coursemanagement.dto.module.UpdateModuleRequest;
import com.dfedorino.coursemanagement.repository.exception.NotFoundException;
import com.dfedorino.coursemanagement.mapper.ModuleMapper;
import com.dfedorino.coursemanagement.repository.CourseRepository;
import com.dfedorino.coursemanagement.repository.ModuleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ModuleService {

    private final ModuleRepository moduleRepository;
    private final CourseRepository courseRepository;
    private final ModuleMapper moduleMapper;

    @Transactional
    public ModuleDto createModule(CreateModuleRequest request) {
        CourseEntity course = courseRepository.findById(request.courseId())
            .orElseThrow(() -> new NotFoundException("Course not found: " + request.courseId()));
        ModuleEntity module = moduleMapper.toEntity(request);
        module.setCourse(course);
        course.getModules().add(module);
        return moduleMapper.toDto(moduleRepository.save(module));
    }

    @Transactional(readOnly = true)
    public Optional<ModuleDto> findModuleById(Long id) {
        return moduleRepository.findById(id)
            .map(moduleMapper::toDto);
    }

    @Transactional(readOnly = true)
    public List<ModuleDto> findModulesByCourseId(Long courseId) {
        return moduleRepository.findAllByCourseIdOrderByOrderIndexAsc(courseId)
            .stream()
            .map(moduleMapper::toDto)
            .toList();
    }

    @Transactional
    public ModuleDto updateModule(Long id, UpdateModuleRequest request) {
        ModuleEntity module = findModuleEntity(id);
        moduleMapper.updateEntity(request, module);
        return moduleMapper.toDto(module);
    }

    @Transactional
    public void deleteModule(Long id) {
        ModuleEntity module = findModuleEntity(id);
        CourseEntity course = module.getCourse();
        course.getModules().remove(module);
        moduleRepository.delete(module);
    }

    private ModuleEntity findModuleEntity(Long id) {
        return moduleRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Module not found: " + id));
    }
}