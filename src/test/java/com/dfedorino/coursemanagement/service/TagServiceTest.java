package com.dfedorino.coursemanagement.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.dfedorino.coursemanagement.domain.tag.TagEntity;
import com.dfedorino.coursemanagement.dto.tag.CreateTagRequest;
import com.dfedorino.coursemanagement.dto.tag.TagDto;
import com.dfedorino.coursemanagement.dto.tag.UpdateTagRequest;
import com.dfedorino.coursemanagement.repository.TagRepository;
import com.dfedorino.coursemanagement.repository.exception.NotFoundException;
import com.dfedorino.coursemanagement.service.exception.BusinessRuleException;
import com.dfedorino.coursemanagement.util.TestDataFactory;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class TagServiceTest {

    @Autowired
    TagService tagService;
    @Autowired
    TagRepository tagRepository;
    @Autowired
    TestDataFactory factory;

    @Test
    void createTag_savesTag() {
        TagDto dto = tagService.createTag(new CreateTagRequest("Java"));

        assertThat(dto.id()).isNotNull();
        assertThat(dto.name()).isEqualTo("Java");
        assertThat(tagService.findTagById(dto.id())).isPresent();
    }

    @Test
    void createTag_duplicateName_throws() {
        tagService.createTag(new CreateTagRequest("Spring"));

        assertThatThrownBy(() -> tagService.createTag(new CreateTagRequest("Spring")))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessageContaining("Spring");
    }

    @Test
    void findTagById_missing_returnsEmpty() {
        assertThat(tagService.findTagById(999L)).isEmpty();
    }

    @Test
    void findTagById_existing_returnsTag() {
        TagDto created = tagService.createTag(new CreateTagRequest("Hibernate"));

        assertThat(tagService.findTagById(created.id()))
            .isPresent()
            .get()
            .extracting(TagDto::name)
            .isEqualTo("Hibernate");
    }

    @Test
    void findTagByName_existing_returnsTag() {
        tagService.createTag(new CreateTagRequest("JPA"));

        assertThat(tagService.findTagByName("JPA")).isPresent();
    }

    @Test
    void findTagByName_missing_returnsEmpty() {
        assertThat(tagService.findTagByName("Unknown")).isEmpty();
    }

    @Test
    void findAllTags_returnsAll() {
        tagService.createTag(new CreateTagRequest("a"));
        tagService.createTag(new CreateTagRequest("b"));
        tagService.createTag(new CreateTagRequest("c"));

        List<TagDto> all = tagService.findAllTags();

        assertThat(all).hasSize(3);
        assertThat(all).extracting(TagDto::name).containsExactlyInAnyOrder("a", "b", "c");
    }

    @Test
    void updateTag_renames() {
        TagDto created = tagService.createTag(new CreateTagRequest("OldTag"));

        TagDto updated = tagService.updateTag(created.id(),
            new UpdateTagRequest("NewTag"));

        assertThat(updated.name()).isEqualTo("NewTag");
        assertThat(tagService.findTagById(created.id()))
            .get()
            .extracting(TagDto::name)
            .isEqualTo("NewTag");
    }

    @Test
    void updateTag_nameTaken_throws() {
        tagService.createTag(new CreateTagRequest("Taken"));
        TagDto other = tagService.createTag(new CreateTagRequest("Other"));

        assertThatThrownBy(() -> tagService.updateTag(other.id(),
            new UpdateTagRequest("Taken")))
            .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void updateTag_missing_throws() {
        assertThatThrownBy(() -> tagService.updateTag(999L,
            new UpdateTagRequest("X")))
            .isInstanceOf(NotFoundException.class);
    }

    @Test
    void deleteTag_removesTag() {
        TagDto created = tagService.createTag(new CreateTagRequest("ToDelete"));

        tagService.deleteTag(created.id());

        assertThat(tagService.findTagById(created.id())).isEmpty();
    }

    @Test
    void deleteTag_missing_throws() {
        assertThatThrownBy(() -> tagService.deleteTag(999L))
            .isInstanceOf(NotFoundException.class);
    }

    @Test
    void deleteTag_withCourses_throws() {
        TagDto created = tagService.createTag(new CreateTagRequest("InUse"));
        TagEntity tag = tagRepository.findById(created.id()).orElseThrow();
        factory.createCourse(null, List.of(tag));

        assertThatThrownBy(() -> tagService.deleteTag(created.id()))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessageContaining("courses");
    }
}
