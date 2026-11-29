package com.dfedorino.coursemanagement.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.dfedorino.coursemanagement.dto.course.CourseDto;
import com.dfedorino.coursemanagement.dto.course.CreateCourseRequest;
import com.dfedorino.coursemanagement.dto.lesson.CreateLessonRequest;
import com.dfedorino.coursemanagement.dto.lesson.LessonDto;
import com.dfedorino.coursemanagement.dto.lesson.UpdateLessonRequest;
import com.dfedorino.coursemanagement.dto.module.CreateModuleRequest;
import com.dfedorino.coursemanagement.dto.module.ModuleDto;
import com.dfedorino.coursemanagement.repository.exception.NotFoundException;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class LessonServiceTest {

    @Autowired
    LessonService lessonService;
    @Autowired
    ModuleService moduleService;
    @Autowired
    CourseService courseService;

    @Test
    void createLesson_savesLesson() {
        ModuleDto module = createModule();

        LessonDto dto = lessonService.createLesson(
            new CreateLessonRequest(module.id(), "L1", 1, "content", "http://v"));

        assertThat(dto.id()).isNotNull();
        assertThat(dto.moduleId()).isEqualTo(module.id());
        assertThat(dto.moduleTitle()).isEqualTo("M");
        assertThat(dto.title()).isEqualTo("L1");
        assertThat(dto.orderIndex()).isEqualTo(1);
        assertThat(dto.content()).isEqualTo("content");
        assertThat(dto.videoUrl()).isEqualTo("http://v");
        assertThat(lessonService.findLessonById(dto.id())).isPresent();
    }

    @Test
    void createLesson_missingModule_throws() {
        assertThatThrownBy(() -> lessonService.createLesson(
            new CreateLessonRequest(999L, "L1", 1, null, null)))
            .isInstanceOf(NotFoundException.class);
    }

    @Test
    void findLessonById_missing_returnsEmpty() {
        assertThat(lessonService.findLessonById(999L)).isEmpty();
    }

    @Test
    void findLessonsByModuleId_returnsSortedByOrderIndex() {
        ModuleDto module = createModule();
        lessonService.createLesson(new CreateLessonRequest(module.id(), "L3", 3, null, null));
        lessonService.createLesson(new CreateLessonRequest(module.id(), "L1", 1, null, null));
        lessonService.createLesson(new CreateLessonRequest(module.id(), "L2", 2, null, null));

        List<LessonDto> list = lessonService.findLessonsByModuleId(module.id());

        assertThat(list).extracting(LessonDto::title).containsExactly("L1", "L2", "L3");
    }

    @Test
    void updateLesson_changesFields() {
        ModuleDto module = createModule();
        LessonDto created = lessonService.createLesson(
            new CreateLessonRequest(module.id(), "Old", 1, "old c", "old v"));

        LessonDto updated = lessonService.updateLesson(created.id(),
            new UpdateLessonRequest("New", 5, null, "new v"));

        assertThat(updated.title()).isEqualTo("New");
        assertThat(updated.orderIndex()).isEqualTo(5);
        assertThat(updated.content()).isEqualTo("old c"); // null → не тронут
        assertThat(updated.videoUrl()).isEqualTo("new v");
    }

    @Test
    void updateLesson_missing_throws() {
        assertThatThrownBy(() -> lessonService.updateLesson(999L,
            new UpdateLessonRequest("X", 1, null, null)))
            .isInstanceOf(NotFoundException.class);
    }

    @Test
    void deleteLesson_removesLesson() {
        ModuleDto module = createModule();
        LessonDto created = lessonService.createLesson(
            new CreateLessonRequest(module.id(), "L1", 1, null, null));

        lessonService.deleteLesson(created.id());

        assertThat(lessonService.findLessonById(created.id())).isEmpty();
    }

    @Test
    void deleteLesson_missing_throws() {
        assertThatThrownBy(() -> lessonService.deleteLesson(999L))
            .isInstanceOf(NotFoundException.class);
    }

    private ModuleDto createModule() {
        CourseDto course = courseService.createCourse(
            new CreateCourseRequest("C", null, null, null, null, null, null));
        return moduleService.createModule(
            new CreateModuleRequest(course.id(), "M", 1, null));
    }
}