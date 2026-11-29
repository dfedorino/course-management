package com.dfedorino.coursemanagement.util;

import com.dfedorino.coursemanagement.domain.category.CategoryEntity;
import com.dfedorino.coursemanagement.domain.course.CourseEntity;
import com.dfedorino.coursemanagement.domain.course.EnrollmentEntity;
import com.dfedorino.coursemanagement.domain.course.EnrollmentStatus;
import com.dfedorino.coursemanagement.domain.module.LessonEntity;
import com.dfedorino.coursemanagement.domain.module.ModuleEntity;
import com.dfedorino.coursemanagement.domain.tag.TagEntity;
import com.dfedorino.coursemanagement.domain.user.ProfileEntity;
import com.dfedorino.coursemanagement.domain.user.Role;
import com.dfedorino.coursemanagement.domain.user.UserEntity;
import com.dfedorino.coursemanagement.repository.CourseRepository;
import com.dfedorino.coursemanagement.repository.EnrollmentRepository;
import com.dfedorino.coursemanagement.repository.LessonRepository;
import com.dfedorino.coursemanagement.repository.ModuleRepository;
import com.dfedorino.coursemanagement.repository.ProfileRepository;
import com.dfedorino.coursemanagement.repository.UserRepository;
import java.time.LocalDateTime;
import java.util.Collection;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TestDataFactory {

    private final UserRepository userRepository;
    private final ProfileRepository profileRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final ModuleRepository moduleRepository;
    private final LessonRepository lessonRepository;

    public UserEntity createStudent(String email) {
        UserEntity user = new UserEntity();
        user.setName("Test Student");
        user.setEmail(email);
        user.setRole(Role.STUDENT);
        return userRepository.save(user);
    }

    public UserEntity createTeacher(String email) {
        UserEntity user = new UserEntity();
        user.setName("Test Teacher");
        user.setEmail(email);
        user.setRole(Role.TEACHER);
        return userRepository.save(user);
    }

    public ProfileEntity createProfileFor(UserEntity user) {
        ProfileEntity profile = new ProfileEntity();
        profile.setBio("Test bio");
        profile.setAvatarUrl("https://example.com/avatar.png");
        profile.setUser(user);
        return profileRepository.save(profile);
    }

    public CourseEntity createCourse(CategoryEntity category, Collection<TagEntity> tags) {
        CourseEntity course = new CourseEntity();
        course.setTitle("Test Course");
        course.setDescription("Test description");
        if (category != null) {
            course.setCategory(category);
        }
        if (tags != null) {
            course.getTags().addAll(tags);
        }
        return courseRepository.save(course);
    }

    public EnrollmentEntity createEnrollment(UserEntity student, CourseEntity course) {
        EnrollmentEntity enrollment = new EnrollmentEntity();
        enrollment.setUser(student);
        enrollment.setCourse(course);
        enrollment.setStatus(EnrollmentStatus.ACTIVE);
        enrollment.setEnrollDate(LocalDateTime.now());
        return enrollmentRepository.save(enrollment);
    }

    public ModuleEntity createModule(CourseEntity course, int orderIndex) {
        ModuleEntity module = new ModuleEntity();
        module.setTitle("Test Module " + orderIndex);
        module.setOrderIndex(orderIndex);
        module.setCourse(course);
        return moduleRepository.save(module);
    }

    public LessonEntity createLesson(ModuleEntity module, int orderIndex) {
        LessonEntity lesson = new LessonEntity();
        lesson.setTitle("Test Lesson " + orderIndex);
        lesson.setOrderIndex(orderIndex);
        lesson.setModule(module);
        return lessonRepository.save(lesson);
    }
}