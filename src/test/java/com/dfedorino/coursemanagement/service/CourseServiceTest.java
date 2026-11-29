package com.dfedorino.coursemanagement.service;

import com.dfedorino.coursemanagement.domain.course.CourseEntity;
import com.dfedorino.coursemanagement.domain.review.CourseReviewEntity;
import com.dfedorino.coursemanagement.domain.user.Role;
import com.dfedorino.coursemanagement.dto.category.CreateCategoryRequest;
import com.dfedorino.coursemanagement.dto.course.CourseDto;
import com.dfedorino.coursemanagement.dto.course.CreateCourseRequest;
import com.dfedorino.coursemanagement.dto.course.UpdateCourseRequest;
import com.dfedorino.coursemanagement.dto.tag.CreateTagRequest;
import com.dfedorino.coursemanagement.dto.user.CreateUserRequest;
import com.dfedorino.coursemanagement.dto.user.UserDto;
import com.dfedorino.coursemanagement.service.exception.BusinessRuleException;
import com.dfedorino.coursemanagement.repository.exception.NotFoundException;
import com.dfedorino.coursemanagement.repository.CourseRepository;
import com.dfedorino.coursemanagement.repository.CourseReviewRepository;
import com.dfedorino.coursemanagement.util.TestDataFactory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class CourseServiceTest {

    @Autowired CourseService courseService;
    @Autowired CategoryService categoryService;
    @Autowired TagService tagService;
    @Autowired UserService userService;
    @Autowired CourseRepository courseRepository;
    @Autowired CourseReviewRepository courseReviewRepository;
    @Autowired TestDataFactory factory;

    // ---------- create ----------

    @Test
    void createCourse_minimalFields() {
        CourseDto dto = courseService.createCourse(
            new CreateCourseRequest("Course", null, null, null, null, null, null));

        assertThat(dto.id()).isNotNull();
        assertThat(dto.title()).isEqualTo("Course");
        assertThat(dto.categoryId()).isNull();
        assertThat(dto.teacherId()).isNull();
        assertThat(dto.tagIds()).isEmpty();
        assertThat(courseService.findCourseById(dto.id())).isPresent();
    }

    @Test
    void createCourse_withAllRelations() {
        var category = categoryService.createCategory(new CreateCategoryRequest("Programming"));
        var tag = tagService.createTag(new CreateTagRequest("Java"));
        UserDto teacher = userService.createUser(
            new CreateUserRequest("T", "teacher@example.com", Role.TEACHER));

        CourseDto dto = courseService.createCourse(new CreateCourseRequest(
            "Full", "Desc", 10, LocalDate.now(),
            category.id(), teacher.id(), Set.of(tag.id())));

        assertThat(dto.categoryId()).isEqualTo(category.id());
        assertThat(dto.categoryName()).isEqualTo("Programming");
        assertThat(dto.teacherId()).isEqualTo(teacher.id());
        assertThat(dto.teacherName()).isEqualTo("T");
        assertThat(dto.tagIds()).containsExactly(tag.id());
    }

    @Test
    void createCourse_missingCategory_throws() {
        assertThatThrownBy(() -> courseService.createCourse(new CreateCourseRequest(
            "X", null, null, null, 999L, null, null)))
            .isInstanceOf(NotFoundException.class);
    }

    @Test
    void createCourse_missingTeacher_throws() {
        assertThatThrownBy(() -> courseService.createCourse(new CreateCourseRequest(
            "X", null, null, null, null, 999L, null)))
            .isInstanceOf(NotFoundException.class);
    }

    @Test
    void createCourse_deletedTeacher_throws() {
        UserDto teacher = userService.createUser(
            new CreateUserRequest("T", "del-teacher@example.com", Role.TEACHER));
        userService.deleteUser(teacher.id());

        assertThatThrownBy(() -> courseService.createCourse(new CreateCourseRequest(
            "X", null, null, null, null, teacher.id(), null)))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessageContaining("deleted");
    }

    @Test
    void createCourse_nonTeacherRole_throws() {
        UserDto student = userService.createUser(
            new CreateUserRequest("S", "not-teacher@example.com", Role.STUDENT));

        assertThatThrownBy(() -> courseService.createCourse(new CreateCourseRequest(
            "X", null, null, null, null, student.id(), null)))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessageContaining("not a teacher");
    }

    @Test
    void createCourse_missingTags_throws() {
        assertThatThrownBy(() -> courseService.createCourse(new CreateCourseRequest(
            "X", null, null, null, null, null, Set.of(999L))))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessageContaining("tags");
    }

    // ---------- find ----------

    @Test
    void findCourseById_missing_returnsEmpty() {
        assertThat(courseService.findCourseById(999L)).isEmpty();
    }

    @Test
    void findAllCourses_returnsAll() {
        courseService.createCourse(new CreateCourseRequest("A", null, null, null, null, null, null));
        courseService.createCourse(new CreateCourseRequest("B", null, null, null, null, null, null));

        assertThat(courseService.findAllCourses()).hasSize(2);
    }

    // ---------- update scalars ----------

    @Test
    void updateCourse_changesScalarFields_only() {
        var category = categoryService.createCategory(new CreateCategoryRequest("Cat"));
        var tag = tagService.createTag(new CreateTagRequest("Tag"));
        UserDto teacher = userService.createUser(
            new CreateUserRequest("T", "u-teacher@example.com", Role.TEACHER));
        CourseDto created = courseService.createCourse(new CreateCourseRequest(
            "Old", "old desc", 5, LocalDate.now(),
            category.id(), teacher.id(), Set.of(tag.id())));

        CourseDto updated = courseService.updateCourse(created.id(),
            new UpdateCourseRequest("New", null, 10, null));

        assertThat(updated.title()).isEqualTo("New");
        assertThat(updated.description()).isEqualTo("old desc"); // null → не тронуто
        assertThat(updated.duration()).isEqualTo(10);
        // связи не тронуты updateCourse
        assertThat(updated.categoryId()).isEqualTo(category.id());
        assertThat(updated.teacherId()).isEqualTo(teacher.id());
        assertThat(updated.tagIds()).containsExactly(tag.id());
    }

    @Test
    void updateCourse_missing_throws() {
        assertThatThrownBy(() -> courseService.updateCourse(999L,
            new UpdateCourseRequest("X", null, null, null)))
            .isInstanceOf(NotFoundException.class);
    }

    // ---------- replace category ----------

    @Test
    void replaceCourseCategory_setsAndClears() {
        var cat1 = categoryService.createCategory(new CreateCategoryRequest("C1"));
        var cat2 = categoryService.createCategory(new CreateCategoryRequest("C2"));
        CourseDto created = courseService.createCourse(
            new CreateCourseRequest("X", null, null, null, cat1.id(), null, null));

        CourseDto replaced = courseService.replaceCourseCategory(created.id(), cat2.id());
        assertThat(replaced.categoryId()).isEqualTo(cat2.id());
        assertThat(replaced.categoryName()).isEqualTo("C2");

        CourseDto cleared = courseService.replaceCourseCategory(created.id(), null);
        assertThat(cleared.categoryId()).isNull();
    }

    @Test
    void replaceCourseCategory_missingCategory_throws() {
        CourseDto created = courseService.createCourse(
            new CreateCourseRequest("X", null, null, null, null, null, null));

        assertThatThrownBy(() -> courseService.replaceCourseCategory(created.id(), 999L))
            .isInstanceOf(NotFoundException.class);
    }

    @Test
    void replaceCourseCategory_missingCourse_throws() {
        assertThatThrownBy(() -> courseService.replaceCourseCategory(999L, null))
            .isInstanceOf(NotFoundException.class);
    }

    // ---------- replace teacher ----------

    @Test
    void replaceCourseTeacher_setsAndClears() {
        UserDto t1 = userService.createUser(
            new CreateUserRequest("T1", "t1@example.com", Role.TEACHER));
        UserDto t2 = userService.createUser(
            new CreateUserRequest("T2", "t2@example.com", Role.TEACHER));
        CourseDto created = courseService.createCourse(
            new CreateCourseRequest("X", null, null, null, null, t1.id(), null));

        CourseDto replaced = courseService.replaceCourseTeacher(created.id(), t2.id());
        assertThat(replaced.teacherId()).isEqualTo(t2.id());
        assertThat(replaced.teacherName()).isEqualTo("T2");

        CourseDto cleared = courseService.replaceCourseTeacher(created.id(), null);
        assertThat(cleared.teacherId()).isNull();
    }

    @Test
    void replaceCourseTeacher_notTeacherRole_throws() {
        UserDto student = userService.createUser(
            new CreateUserRequest("S", "s-role@example.com", Role.STUDENT));
        CourseDto created = courseService.createCourse(
            new CreateCourseRequest("X", null, null, null, null, null, null));

        assertThatThrownBy(() -> courseService.replaceCourseTeacher(created.id(), student.id()))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessageContaining("not a teacher");
    }

    @Test
    void replaceCourseTeacher_deletedTeacher_throws() {
        UserDto teacher = userService.createUser(
            new CreateUserRequest("T", "del-t@example.com", Role.TEACHER));
        userService.deleteUser(teacher.id());
        CourseDto created = courseService.createCourse(
            new CreateCourseRequest("X", null, null, null, null, null, null));

        assertThatThrownBy(() -> courseService.replaceCourseTeacher(created.id(), teacher.id()))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessageContaining("deleted");
    }

    // ---------- replace tags ----------

    @Test
    void replaceCourseTags_replacesAll() {
        var tag1 = tagService.createTag(new CreateTagRequest("A"));
        var tag2 = tagService.createTag(new CreateTagRequest("B"));
        var tag3 = tagService.createTag(new CreateTagRequest("C"));
        CourseDto created = courseService.createCourse(
            new CreateCourseRequest("X", null, null, null, null, null, Set.of(tag1.id())));

        CourseDto replaced = courseService.replaceCourseTags(created.id(),
            Set.of(tag2.id(), tag3.id()));
        assertThat(replaced.tagIds()).containsExactlyInAnyOrder(tag2.id(), tag3.id());

        CourseDto cleared = courseService.replaceCourseTags(created.id(), Set.of());
        assertThat(cleared.tagIds()).isEmpty();

        CourseDto clearedNull = courseService.replaceCourseTags(created.id(), null);
        assertThat(clearedNull.tagIds()).isEmpty();
    }

    @Test
    void replaceCourseTags_missingTag_throws() {
        CourseDto created = courseService.createCourse(
            new CreateCourseRequest("X", null, null, null, null, null, null));

        assertThatThrownBy(() -> courseService.replaceCourseTags(created.id(), Set.of(999L)))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessageContaining("tags");
    }

    // ---------- delete ----------

    @Test
    void deleteCourse_removesCourse() {
        CourseDto created = courseService.createCourse(
            new CreateCourseRequest("ToDelete", null, null, null, null, null, null));

        courseService.deleteCourse(created.id());

        assertThat(courseService.findCourseById(created.id())).isEmpty();
    }

    @Test
    void deleteCourse_missing_throws() {
        assertThatThrownBy(() -> courseService.deleteCourse(999L))
            .isInstanceOf(NotFoundException.class);
    }

    @Test
    void deleteCourse_withEnrollments_throws() {
        CourseDto created = courseService.createCourse(
            new CreateCourseRequest("WithEnr", null, null, null, null, null, null));
        CourseEntity course = courseRepository.findById(created.id()).orElseThrow();
        var student = factory.createStudent("enrolled@example.com");
        factory.createEnrollment(student, course);

        assertThatThrownBy(() -> courseService.deleteCourse(created.id()))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessageContaining("enrollments");
    }

    @Test
    void deleteCourse_withReviews_throws() {
        CourseDto created = courseService.createCourse(
            new CreateCourseRequest("WithRev", null, null, null, null, null, null));
        CourseEntity course = courseRepository.findById(created.id()).orElseThrow();
        var student = factory.createStudent("reviewer@example.com");

        CourseReviewEntity review = new CourseReviewEntity();
        review.setRating(5);
        review.setComment("Great");
        review.setCourse(course);
        review.setStudent(student);
        courseReviewRepository.save(review);

        assertThatThrownBy(() -> courseService.deleteCourse(created.id()))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessageContaining("reviews");
    }
}