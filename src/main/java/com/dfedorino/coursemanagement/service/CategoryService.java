package com.dfedorino.coursemanagement.service;

import com.dfedorino.coursemanagement.domain.category.CategoryEntity;
import com.dfedorino.coursemanagement.dto.category.CategoryDto;
import com.dfedorino.coursemanagement.dto.category.CreateCategoryRequest;
import com.dfedorino.coursemanagement.dto.category.UpdateCategoryRequest;
import com.dfedorino.coursemanagement.mapper.CategoryMapper;
import com.dfedorino.coursemanagement.repository.CategoryRepository;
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
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final CourseRepository courseRepository;
    private final CategoryMapper categoryMapper;

    @Transactional
    public CategoryDto createCategory(CreateCategoryRequest request) {
        if (categoryRepository.existsByName(request.name())) {
            throw new BusinessRuleException("Category already exists: " + request.name());
        }
        return categoryMapper.toDto(categoryRepository.save(categoryMapper.toEntity(request)));
    }

    @Transactional(readOnly = true)
    public Optional<CategoryDto> findCategoryById(Long id) {
        return categoryRepository.findById(id).map(categoryMapper::toDto);
    }

    @Transactional(readOnly = true)
    public Optional<CategoryDto> findCategoryByName(String name) {
        return categoryRepository.findByName(name).map(categoryMapper::toDto);
    }

    @Transactional(readOnly = true)
    public List<CategoryDto> findAllCategories() {
        return categoryRepository.findAll()
            .stream()
            .map(categoryMapper::toDto)
            .toList();
    }

    @Transactional
    public CategoryDto updateCategory(Long id, UpdateCategoryRequest request) {
        CategoryEntity entity = categoryRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Category not found: " + id));
        if (request.name() != null && !request.name().equals(entity.getName())
            && categoryRepository.existsByName(request.name())) {
            throw new BusinessRuleException("Category already exists: " + request.name());
        }
        categoryMapper.updateEntity(request, entity);
        return categoryMapper.toDto(entity);
    }

    @Transactional
    public void deleteCategory(Long id) {
        CategoryEntity entity = categoryRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Category not found: " + id));
        if (courseRepository.existsByCategoryId(id)) {
            throw new BusinessRuleException(
                "Cannot delete category " + id + ": it has courses");
        }
        categoryRepository.delete(entity);
    }
}