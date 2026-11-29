package com.dfedorino.coursemanagement.controller;

import com.dfedorino.coursemanagement.dto.module.CreateModuleRequest;
import com.dfedorino.coursemanagement.dto.module.ModuleDto;
import com.dfedorino.coursemanagement.dto.module.UpdateModuleRequest;
import com.dfedorino.coursemanagement.repository.exception.NotFoundException;
import com.dfedorino.coursemanagement.service.ModuleService;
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
@RequestMapping("/api/modules")
@RequiredArgsConstructor
public class ModuleController {

    private final ModuleService moduleService;

    @GetMapping("/{id}")
    public ModuleDto findById(@PathVariable Long id) {
        return moduleService.findModuleById(id)
            .orElseThrow(() -> new NotFoundException("Module not found: " + id));
    }

    @GetMapping("/by-course/{courseId}")
    public List<ModuleDto> findByCourse(@PathVariable Long courseId) {
        return moduleService.findModulesByCourseId(courseId);
    }

    @PostMapping
    public ResponseEntity<ModuleDto> create(@Valid @RequestBody CreateModuleRequest request) {
        ModuleDto created = moduleService.createModule(request);
        return ResponseEntity.created(URI.create("/api/modules/" + created.id())).body(created);
    }

    @PutMapping("/{id}")
    public ModuleDto update(@PathVariable Long id, @Valid @RequestBody UpdateModuleRequest request) {
        return moduleService.updateModule(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        moduleService.deleteModule(id);
        return ResponseEntity.noContent().build();
    }
}