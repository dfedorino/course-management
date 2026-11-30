package com.dfedorino.coursemanagement.integration;

import static org.assertj.core.api.Assertions.assertThat;

import com.dfedorino.coursemanagement.domain.category.CategoryEntity;
import com.dfedorino.coursemanagement.domain.course.CourseEntity;
import com.dfedorino.coursemanagement.domain.tag.TagEntity;
import com.dfedorino.coursemanagement.domain.user.Profile;
import com.dfedorino.coursemanagement.domain.user.Role;
import com.dfedorino.coursemanagement.domain.user.UserEntity;
import com.dfedorino.coursemanagement.repository.CategoryRepository;
import com.dfedorino.coursemanagement.repository.CourseRepository;
import com.dfedorino.coursemanagement.repository.TagRepository;
import com.dfedorino.coursemanagement.repository.UserRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class RepositoryCrudTest {

    @Autowired
    UserRepository userRepository;
    @Autowired
    CategoryRepository categoryRepository;
    @Autowired
    TagRepository tagRepository;
    @Autowired
    CourseRepository courseRepository;

    // ---------- User (со встроенным Profile) ----------

    @Test
    void user_create_read_update_delete() {
        UserEntity user = new UserEntity();
        user.setName("Alice");
        user.setEmail("crud-alice@example.com");
        user.setRole(Role.STUDENT);
        user.setProfile(new Profile("bio", "http://a.png"));

        UserEntity saved = userRepository.save(user);
        assertThat(saved.getId()).isNotNull();

        Optional<UserEntity> found = userRepository.findById(saved.getId());
        assertThat(found).isPresent();
        assertThat(found.get().getEmail()).isEqualTo("crud-alice@example.com");
        assertThat(found.get().getProfile()).isNotNull();
        assertThat(found.get().getProfile().getBio()).isEqualTo("bio");

        found.get().setName("Alice Updated");
        userRepository.flush();
        assertThat(userRepository.findById(saved.getId()).orElseThrow().getName())
            .isEqualTo("Alice Updated");

        userRepository.delete(saved);
        userRepository.flush();
        assertThat(userRepository.findById(saved.getId())).isEmpty();
    }

    @Test
    void user_existsByEmailAndDeletedAtIsNull() {
        UserEntity user = new UserEntity();
        user.setName("Bob");
        user.setEmail("crud-bob@example.com");
        user.setRole(Role.STUDENT);
        user.setProfile(new Profile());
        userRepository.save(user);

        assertThat(userRepository.existsByEmailAndDeletedAtIsNull("crud-bob@example.com")).isTrue();
        assertThat(
            userRepository.existsByEmailAndDeletedAtIsNull("nonexistent@example.com")).isFalse();
    }

    // ---------- Category ----------

    @Test
    void category_create_read_update_delete() {
        CategoryEntity category = new CategoryEntity();
        category.setName("CRUD-Category");

        CategoryEntity saved = categoryRepository.save(category);
        assertThat(saved.getId()).isNotNull();

        assertThat(categoryRepository.findById(saved.getId())).isPresent();
        assertThat(categoryRepository.findByName("CRUD-Category")).isPresent();

        saved.setName("CRUD-Category-Renamed");
        categoryRepository.flush();
        assertThat(categoryRepository.findById(saved.getId()).orElseThrow().getName())
            .isEqualTo("CRUD-Category-Renamed");

        categoryRepository.delete(saved);
        categoryRepository.flush();
        assertThat(categoryRepository.findById(saved.getId())).isEmpty();
    }

    // ---------- Tag + ManyToMany с Course ----------

    @Test
    void tag_and_course_manyToMany() {
        CategoryEntity category = new CategoryEntity();
        category.setName("M2M-Cat");
        categoryRepository.save(category);

        TagEntity tag1 = new TagEntity();
        tag1.setName("m2m-tag-1");
        TagEntity tag2 = new TagEntity();
        tag2.setName("m2m-tag-2");
        tagRepository.saveAll(List.of(tag1, tag2));

        CourseEntity course = new CourseEntity();
        course.setTitle("M2M Course");
        course.setCategory(category);
        course.getTags().add(tag1);
        course.getTags().add(tag2);
        CourseEntity savedCourse = courseRepository.save(course);

        CourseEntity reloaded = courseRepository.findById(savedCourse.getId()).orElseThrow();
        assertThat(reloaded.getTags()).hasSize(2);
        assertThat(reloaded.getTags())
            .extracting(TagEntity::getName)
            .containsExactlyInAnyOrder("m2m-tag-1", "m2m-tag-2");

        // Удаление course не удаляет tag (нет каскада) — join-строки удалятся
        courseRepository.delete(reloaded);
        courseRepository.flush();
        assertThat(tagRepository.findById(tag1.getId())).isPresent();
        assertThat(tagRepository.findById(tag2.getId())).isPresent();
    }
}