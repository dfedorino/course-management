package com.dfedorino.coursemanagement.service;

import com.dfedorino.coursemanagement.domain.category.CategoryEntity;
import com.dfedorino.coursemanagement.dto.category.CategoryDto;
import com.dfedorino.coursemanagement.dto.category.CreateCategoryRequest;
import com.dfedorino.coursemanagement.dto.category.UpdateCategoryRequest;
import com.dfedorino.coursemanagement.service.exception.BusinessRuleException;
import com.dfedorino.coursemanagement.repository.exception.NotFoundException;
import com.dfedorino.coursemanagement.repository.CategoryRepository;
import com.dfedorino.coursemanagement.util.TestDataFactory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class CategoryServiceTest {

    @Autowired CategoryService categoryService;
    @Autowired CategoryRepository categoryRepository;
    @Autowired TestDataFactory factory;

    @Test
    void createCategory_savesCategory() {
        CategoryDto dto = categoryService.createCategory(new CreateCategoryRequest("Programming"));

        assertThat(dto.id()).isNotNull();
        assertThat(dto.name()).isEqualTo("Programming");
        assertThat(categoryService.findCategoryById(dto.id())).isPresent();
    }

    @Test
    void createCategory_duplicateName_throws() {
        categoryService.createCategory(new CreateCategoryRequest("Design"));

        assertThatThrownBy(() -> categoryService.createCategory(new CreateCategoryRequest("Design")))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessageContaining("Design");
    }

    @Test
    void findCategoryById_missing_returnsEmpty() {
        assertThat(categoryService.findCategoryById(999L)).isEmpty();
    }

    @Test
    void findCategoryById_existing_returnsCategory() {
        CategoryDto created = categoryService.createCategory(new CreateCategoryRequest("Marketing"));

        assertThat(categoryService.findCategoryById(created.id()))
            .isPresent()
            .get()
            .extracting(CategoryDto::name)
            .isEqualTo("Marketing");
    }

    @Test
    void findCategoryByName_existing_returnsCategory() {
        categoryService.createCategory(new CreateCategoryRequest("Science"));

        assertThat(categoryService.findCategoryByName("Science")).isPresent();
    }

    @Test
    void findCategoryByName_missing_returnsEmpty() {
        assertThat(categoryService.findCategoryByName("Unknown")).isEmpty();
    }

    @Test
    void findAllCategories_returnsAll() {
        categoryService.createCategory(new CreateCategoryRequest("A"));
        categoryService.createCategory(new CreateCategoryRequest("B"));
        categoryService.createCategory(new CreateCategoryRequest("C"));

        List<CategoryDto> all = categoryService.findAllCategories();

        assertThat(all).hasSize(3);
        assertThat(all).extracting(CategoryDto::name).containsExactlyInAnyOrder("A", "B", "C");
    }

    @Test
    void updateCategory_renames() {
        CategoryDto created = categoryService.createCategory(new CreateCategoryRequest("OldName"));

        CategoryDto updated = categoryService.updateCategory(created.id(),
            new UpdateCategoryRequest("NewName"));

        assertThat(updated.name()).isEqualTo("NewName");
        assertThat(categoryService.findCategoryById(created.id()))
            .get()
            .extracting(CategoryDto::name)
            .isEqualTo("NewName");
    }

    @Test
    void updateCategory_nameTaken_throws() {
        categoryService.createCategory(new CreateCategoryRequest("Taken"));
        CategoryDto other = categoryService.createCategory(new CreateCategoryRequest("Other"));

        assertThatThrownBy(() -> categoryService.updateCategory(other.id(),
            new UpdateCategoryRequest("Taken")))
            .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void updateCategory_missing_throws() {
        assertThatThrownBy(() -> categoryService.updateCategory(999L,
            new UpdateCategoryRequest("X")))
            .isInstanceOf(NotFoundException.class);
    }

    @Test
    void deleteCategory_removesCategory() {
        CategoryDto created = categoryService.createCategory(new CreateCategoryRequest("ToDelete"));

        categoryService.deleteCategory(created.id());

        assertThat(categoryService.findCategoryById(created.id())).isEmpty();
    }

    @Test
    void deleteCategory_missing_throws() {
        assertThatThrownBy(() -> categoryService.deleteCategory(999L))
            .isInstanceOf(NotFoundException.class);
    }

    @Test
    void deleteCategory_withCourses_throws() {
        CategoryDto created = categoryService.createCategory(new CreateCategoryRequest("WithCourse"));
        CategoryEntity category = categoryRepository.findById(created.id()).orElseThrow();
        factory.createCourse(category, List.of());

        assertThatThrownBy(() -> categoryService.deleteCategory(created.id()))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessageContaining("courses");
    }
}