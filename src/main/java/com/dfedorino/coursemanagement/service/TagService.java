package com.dfedorino.coursemanagement.service;

import com.dfedorino.coursemanagement.domain.tag.TagEntity;
import com.dfedorino.coursemanagement.dto.tag.TagDto;
import com.dfedorino.coursemanagement.dto.tag.CreateTagRequest;
import com.dfedorino.coursemanagement.dto.tag.UpdateTagRequest;
import com.dfedorino.coursemanagement.mapper.TagMapper;
import com.dfedorino.coursemanagement.repository.TagRepository;
import com.dfedorino.coursemanagement.repository.CourseRepository;
import com.dfedorino.coursemanagement.repository.exception.NotFoundException;
import com.dfedorino.coursemanagement.service.exception.BusinessRuleException;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TagService {

    private final TagRepository TagRepository;
    private final CourseRepository courseRepository;
    private final TagMapper TagMapper;

    @Transactional
    public TagDto createTag(CreateTagRequest request) {
        if (TagRepository.existsByName(request.name())) {
            throw new BusinessRuleException("Tag already exists: " + request.name());
        }
        return TagMapper.toDto(TagRepository.save(TagMapper.toEntity(request)));
    }

    @Transactional(readOnly = true)
    public Optional<TagDto> findTagById(Long id) {
        return TagRepository.findById(id).map(TagMapper::toDto);
    }

    @Transactional(readOnly = true)
    public Optional<TagDto> findTagByName(String name) {
        return TagRepository.findByName(name).map(TagMapper::toDto);
    }

    @Transactional(readOnly = true)
    public List<TagDto> findAllTags() {
        return TagRepository.findAll()
            .stream()
            .map(TagMapper::toDto)
            .toList();
    }

    @Transactional
    public TagDto updateTag(Long id, UpdateTagRequest request) {
        TagEntity entity = TagRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Tag not found: " + id));
        if (request.name() != null && !request.name().equals(entity.getName())
            && TagRepository.existsByName(request.name())) {
            throw new BusinessRuleException("Tag already exists: " + request.name());
        }
        TagMapper.updateEntity(request, entity);
        return TagMapper.toDto(entity);
    }

    @Transactional
    public void deleteTag(Long id) {
        TagEntity entity = TagRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Tag not found: " + id));
        if (courseRepository.existsByTagsId(id)) {
            throw new BusinessRuleException(
                "Cannot delete Tag " + id + ": it has courses");
        }
        TagRepository.delete(entity);
    }
}