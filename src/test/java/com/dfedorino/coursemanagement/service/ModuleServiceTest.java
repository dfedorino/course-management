package com.dfedorino.coursemanagement.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.dfedorino.coursemanagement.dto.course.CourseDto;
import com.dfedorino.coursemanagement.dto.course.CreateCourseRequest;
import com.dfedorino.coursemanagement.dto.module.CreateModuleRequest;
import com.dfedorino.coursemanagement.dto.module.ModuleDto;
import com.dfedorino.coursemanagement.dto.module.UpdateModuleRequest;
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
class ModuleServiceTest {

    @Autowired
    ModuleService moduleService;
    @Autowired
    CourseService courseService;

    @Test
    void createModule_savesModule() {
        CourseDto course = createCourse("C1");

        ModuleDto dto = moduleService.createModule(
            new CreateModuleRequest(course.id(), "M1", 1, "desc"));

        assertThat(dto.id()).isNotNull();
        assertThat(dto.courseId()).isEqualTo(course.id());
        assertThat(dto.courseTitle()).isEqualTo("C1");
        assertThat(dto.title()).isEqualTo("M1");
        assertThat(dto.orderIndex()).isEqualTo(1);
        assertThat(dto.description()).isEqualTo("desc");
        assertThat(moduleService.findModuleById(dto.id())).isPresent();
    }

    @Test
    void createModule_missingCourse_throws() {
        assertThatThrownBy(() -> moduleService.createModule(
            new CreateModuleRequest(999L, "M1", 1, null)))
            .isInstanceOf(NotFoundException.class);
    }

    @Test
    void findModuleById_missing_returnsEmpty() {
        assertThat(moduleService.findModuleById(999L)).isEmpty();
    }

    @Test
    void findModulesByCourseId_returnsSortedByOrderIndex() {
        CourseDto course = createCourse("C1");
        moduleService.createModule(new CreateModuleRequest(course.id(), "M3", 3, null));
        moduleService.createModule(new CreateModuleRequest(course.id(), "M1", 1, null));
        moduleService.createModule(new CreateModuleRequest(course.id(), "M2", 2, null));

        List<ModuleDto> list = moduleService.findModulesByCourseId(course.id());

        assertThat(list).extracting(ModuleDto::title).containsExactly("M1", "M2", "M3");
    }

    @Test
    void updateModule_changesFields() {
        CourseDto course = createCourse("C1");
        ModuleDto created = moduleService.createModule(
            new CreateModuleRequest(course.id(), "Old", 1, "old desc"));

        ModuleDto updated = moduleService.updateModule(created.id(),
            new UpdateModuleRequest("New", 5, null));

        assertThat(updated.title()).isEqualTo("New");
        assertThat(updated.orderIndex()).isEqualTo(5);
        assertThat(updated.description()).isEqualTo("old desc"); // null → не тронут
    }

    @Test
    void updateModule_missing_throws() {
        assertThatThrownBy(() -> moduleService.updateModule(999L,
            new UpdateModuleRequest("X", 1, null)))
            .isInstanceOf(NotFoundException.class);
    }

    @Test
    void deleteModule_removesModule() {
        CourseDto course = createCourse("C1");
        ModuleDto created = moduleService.createModule(
            new CreateModuleRequest(course.id(), "M1", 1, null));

        moduleService.deleteModule(created.id());

        assertThat(moduleService.findModuleById(created.id())).isEmpty();
    }

    @Test
    void deleteModule_missing_throws() {
        assertThatThrownBy(() -> moduleService.deleteModule(999L))
            .isInstanceOf(NotFoundException.class);
    }

    private CourseDto createCourse(String title) {
        return courseService.createCourse(
            new CreateCourseRequest(title, null, null, null, null, null, null));
    }
}