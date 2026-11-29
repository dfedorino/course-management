package com.dfedorino.coursemanagement.controller;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItems;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.dfedorino.coursemanagement.domain.user.Role;
import com.dfedorino.coursemanagement.dto.category.CreateCategoryRequest;
import com.dfedorino.coursemanagement.dto.course.CourseDto;
import com.dfedorino.coursemanagement.dto.course.CreateCourseRequest;
import com.dfedorino.coursemanagement.dto.tag.CreateTagRequest;
import com.dfedorino.coursemanagement.dto.user.CreateUserRequest;
import com.dfedorino.coursemanagement.dto.user.UserDto;
import com.dfedorino.coursemanagement.service.CategoryService;
import com.dfedorino.coursemanagement.service.CourseService;
import com.dfedorino.coursemanagement.service.TagService;
import com.dfedorino.coursemanagement.service.UserService;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class CourseControllerTest {

    @Autowired
    MockMvc mockMvc;
    @Autowired
    ObjectMapper objectMapper;
    @Autowired
    CourseService courseService;
    @Autowired
    CategoryService categoryService;
    @Autowired
    TagService tagService;
    @Autowired
    UserService userService;

    private UserDto createTeacher(String email) {
        return userService.createUser(new CreateUserRequest("T", email, Role.TEACHER));
    }

    private UserDto createStudent(String email) {
        return userService.createUser(new CreateUserRequest("S", email, Role.STUDENT));
    }

    // ---------- create ----------

    @Test
    void create_minimal_returns201() throws Exception {
        String body = """
            {"title":"Course A"}
            """;

        mockMvc.perform(post("/api/courses")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isCreated())
            .andExpect(header().string("Location", containsString("/api/courses/")))
            .andExpect(jsonPath("$.id").isNumber())
            .andExpect(jsonPath("$.title").value("Course A"))
            .andExpect(jsonPath("$.categoryId").isEmpty())
            .andExpect(jsonPath("$.teacherId").isEmpty())
            .andExpect(jsonPath("$.tagIds").isEmpty());
    }

    @Test
    void create_withRelations_returns201() throws Exception {
        var category = categoryService.createCategory(new CreateCategoryRequest("Cat-CC1"));
        var tag = tagService.createTag(new CreateTagRequest("Tag-CC1"));
        UserDto teacher = createTeacher("cc-teacher@example.com");

        var body = new CreateCourseRequest(
            "Course Full", "desc", 10, null,
            category.id(), teacher.id(), Set.of(tag.id()));

        mockMvc.perform(post("/api/courses")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.categoryId").value(category.id()))
            .andExpect(jsonPath("$.categoryName").value("Cat-CC1"))
            .andExpect(jsonPath("$.teacherId").value(teacher.id()))
            .andExpect(jsonPath("$.tagIds[0]").value(tag.id()));
    }

    @Test
    void create_blankTitle_returns400() throws Exception {
        mockMvc.perform(post("/api/courses")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"\"}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value(containsString("title")));
    }

    @Test
    void create_negativeDuration_returns400() throws Exception {
        mockMvc.perform(post("/api/courses")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"X\",\"duration\":-5}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value(containsString("duration")));
    }

    @Test
    void create_missingCategory_returns404() throws Exception {
        mockMvc.perform(post("/api/courses")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"X\",\"categoryId\":999}"))
            .andExpect(status().isNotFound());
    }

    @Test
    void create_nonTeacherRole_returns409() throws Exception {
        UserDto student = createStudent("cc-not-teacher@example.com");

        mockMvc.perform(post("/api/courses")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"X\",\"teacherId\":" + student.id() + "}"))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.message").value(containsString("not a teacher")));
    }

    // ---------- find ----------

    @Test
    void findById_existing_returns200() throws Exception {
        CourseDto course = courseService.createCourse(
            new CreateCourseRequest("Course B", null, null, null, null, null, null));

        mockMvc.perform(get("/api/courses/{id}", course.id()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(course.id()))
            .andExpect(jsonPath("$.title").value("Course B"));
    }

    @Test
    void findById_missing_returns404() throws Exception {
        mockMvc.perform(get("/api/courses/{id}", 999L))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.message").value(containsString("999")));
    }

    @Test
    void findAll_containsCreatedCourses() throws Exception {
        courseService.createCourse(
            new CreateCourseRequest("Course-List-1", null, null, null, null, null, null));
        courseService.createCourse(
            new CreateCourseRequest("Course-List-2", null, null, null, null, null, null));

        mockMvc.perform(get("/api/courses"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[*].title",
                hasItems("Course-List-1", "Course-List-2")));
    }

    // ---------- update ----------

    @Test
    void update_changesScalars_returns200() throws Exception {
        CourseDto course = courseService.createCourse(
            new CreateCourseRequest("Old", "old desc", 5, null, null, null, null));

        mockMvc.perform(put("/api/courses/{id}", course.id())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"New\",\"duration\":10}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.title").value("New"))
            .andExpect(jsonPath("$.duration").value(10))
            .andExpect(jsonPath("$.description").value("old desc"));
    }

    @Test
    void update_blankTitle_returns400() throws Exception {
        CourseDto course = courseService.createCourse(
            new CreateCourseRequest("Keep", null, null, null, null, null, null));

        mockMvc.perform(put("/api/courses/{id}", course.id())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"   \"}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value(containsString("title")));
    }

    @Test
    void update_missing_returns404() throws Exception {
        mockMvc.perform(put("/api/courses/{id}", 999L)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"X\"}"))
            .andExpect(status().isNotFound());
    }

    // ---------- replace category ----------

    @Test
    void replaceCategory_sets_returns200() throws Exception {
        var cat1 = categoryService.createCategory(new CreateCategoryRequest("Cat-A"));
        var cat2 = categoryService.createCategory(new CreateCategoryRequest("Cat-B"));
        CourseDto course = courseService.createCourse(
            new CreateCourseRequest("C", null, null, null, cat1.id(), null, null));

        mockMvc.perform(put("/api/courses/{id}/category", course.id())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"categoryId\":" + cat2.id() + "}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.categoryId").value(cat2.id()))
            .andExpect(jsonPath("$.categoryName").value("Cat-B"));
    }

    @Test
    void replaceCategory_clears_returns200() throws Exception {
        var category = categoryService.createCategory(new CreateCategoryRequest("Cat-C"));
        CourseDto course = courseService.createCourse(
            new CreateCourseRequest("C", null, null, null, category.id(), null, null));

        mockMvc.perform(put("/api/courses/{id}/category", course.id())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.categoryId").isEmpty());
    }

    @Test
    void replaceCategory_missingCategory_returns404() throws Exception {
        CourseDto course = courseService.createCourse(
            new CreateCourseRequest("C", null, null, null, null, null, null));

        mockMvc.perform(put("/api/courses/{id}/category", course.id())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"categoryId\":999}"))
            .andExpect(status().isNotFound());
    }

    // ---------- replace teacher ----------

    @Test
    void replaceTeacher_sets_returns200() throws Exception {
        UserDto t1 = createTeacher("cc-t1@example.com");
        UserDto t2 = createTeacher("cc-t2@example.com");
        CourseDto course = courseService.createCourse(
            new CreateCourseRequest("C", null, null, null, null, t1.id(), null));

        mockMvc.perform(put("/api/courses/{id}/teacher", course.id())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"teacherId\":" + t2.id() + "}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.teacherId").value(t2.id()))
            .andExpect(jsonPath("$.teacherName").value("T"));
    }

    @Test
    void replaceTeacher_nonTeacher_returns409() throws Exception {
        UserDto student = createStudent("cc-t-student@example.com");
        CourseDto course = courseService.createCourse(
            new CreateCourseRequest("C", null, null, null, null, null, null));

        mockMvc.perform(put("/api/courses/{id}/teacher", course.id())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"teacherId\":" + student.id() + "}"))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.message").value(containsString("not a teacher")));
    }

    @Test
    void replaceTeacher_clears_returns200() throws Exception {
        UserDto teacher = createTeacher("cc-t-clear@example.com");
        CourseDto course = courseService.createCourse(
            new CreateCourseRequest("C", null, null, null, null, teacher.id(), null));

        mockMvc.perform(put("/api/courses/{id}/teacher", course.id())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.teacherId").isEmpty());
    }

    // ---------- replace tags ----------

    @Test
    void replaceTags_replacesAll_returns200() throws Exception {
        var tag1 = tagService.createTag(new CreateTagRequest("tg-1"));
        var tag2 = tagService.createTag(new CreateTagRequest("tg-2"));
        var tag3 = tagService.createTag(new CreateTagRequest("tg-3"));
        CourseDto course = courseService.createCourse(
            new CreateCourseRequest("C", null, null, null, null, null, Set.of(tag1.id())));

        String body = "{\"tagIds\":[" + tag2.id() + "," + tag3.id() + "]}";
        mockMvc.perform(put("/api/courses/{id}/tags", course.id())
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.tagIds",
                org.hamcrest.Matchers.containsInAnyOrder(
                    tag2.id().intValue(), tag3.id().intValue())));
    }

    @Test
    void replaceTags_clears_returns200() throws Exception {
        var tag = tagService.createTag(new CreateTagRequest("tg-clear"));
        CourseDto course = courseService.createCourse(
            new CreateCourseRequest("C", null, null, null, null, null, Set.of(tag.id())));

        mockMvc.perform(put("/api/courses/{id}/tags", course.id())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.tagIds").isEmpty());
    }

    @Test
    void replaceTags_missingTag_returns409() throws Exception {
        CourseDto course = courseService.createCourse(
            new CreateCourseRequest("C", null, null, null, null, null, null));

        mockMvc.perform(put("/api/courses/{id}/tags", course.id())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"tagIds\":[999]}"))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.message").value(containsString("tags")));
    }

    // ---------- delete ----------

    @Test
    void delete_returns204() throws Exception {
        CourseDto course = courseService.createCourse(
            new CreateCourseRequest("Del-Me", null, null, null, null, null, null));

        mockMvc.perform(delete("/api/courses/{id}", course.id()))
            .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/courses/{id}", course.id()))
            .andExpect(status().isNotFound());
    }

    @Test
    void delete_missing_returns404() throws Exception {
        mockMvc.perform(delete("/api/courses/{id}", 999L))
            .andExpect(status().isNotFound());
    }
}