package com.dfedorino.coursemanagement.controller;

import com.dfedorino.coursemanagement.dto.tag.CreateTagRequest;
import com.dfedorino.coursemanagement.dto.tag.TagDto;
import com.dfedorino.coursemanagement.dto.tag.UpdateTagRequest;
import com.dfedorino.coursemanagement.repository.exception.NotFoundException;
import com.dfedorino.coursemanagement.service.TagService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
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

@RestController
@RequestMapping("/api/tags")
@RequiredArgsConstructor
public class TagController {

    private final TagService tagService;

    @GetMapping
    public List<TagDto> findAll() { return tagService.findAllTags(); }

    @GetMapping("/{id}")
    public TagDto findById(@PathVariable Long id) {
        return tagService.findTagById(id)
            .orElseThrow(() -> new NotFoundException("Tag not found: " + id));
    }

    @GetMapping("/by-name/{name}")
    public TagDto findByName(@PathVariable String name) {
        return tagService.findTagByName(name)
            .orElseThrow(() -> new NotFoundException("Tag not found by name: " + name));
    }

    @PostMapping
    public ResponseEntity<TagDto> create(@Valid @RequestBody CreateTagRequest request) {
        TagDto created = tagService.createTag(request);
        return ResponseEntity.created(URI.create("/api/tags/" + created.id())).body(created);
    }

    @PutMapping("/{id}")
    public TagDto update(@PathVariable Long id, @Valid @RequestBody UpdateTagRequest request) {
        return tagService.updateTag(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        tagService.deleteTag(id);
        return ResponseEntity.noContent().build();
    }
}
