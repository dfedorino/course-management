package com.dfedorino.coursemanagement.service;

import com.dfedorino.coursemanagement.domain.category.CategoryEntity;
import com.dfedorino.coursemanagement.domain.course.CourseEntity;
import com.dfedorino.coursemanagement.domain.tag.TagEntity;
import com.dfedorino.coursemanagement.domain.user.Role;
import com.dfedorino.coursemanagement.domain.user.UserEntity;
import com.dfedorino.coursemanagement.dto.course.CourseDto;
import com.dfedorino.coursemanagement.dto.course.CreateCourseRequest;
import com.dfedorino.coursemanagement.dto.course.UpdateCourseRequest;
import com.dfedorino.coursemanagement.service.exception.BusinessRuleException;
import com.dfedorino.coursemanagement.repository.exception.NotFoundException;
import com.dfedorino.coursemanagement.mapper.CourseMapper;
import com.dfedorino.coursemanagement.repository.CategoryRepository;
import com.dfedorino.coursemanagement.repository.CourseRepository;
import com.dfedorino.coursemanagement.repository.CourseReviewRepository;
import com.dfedorino.coursemanagement.repository.EnrollmentRepository;
import com.dfedorino.coursemanagement.repository.TagRepository;
import com.dfedorino.coursemanagement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class CourseService {

    private final CourseRepository courseRepository;
    private final CategoryRepository categoryRepository;
    private final TagRepository tagRepository;
    private final UserRepository userRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final CourseReviewRepository courseReviewRepository;
    private final CourseMapper courseMapper;

    @Transactional
    public CourseDto createCourse(CreateCourseRequest request) {
        CourseEntity course = courseMapper.toEntity(request);

        if (request.categoryId() != null) {
            course.setCategory(resolveCategory(request.categoryId()));
        }
        if (request.teacherId() != null) {
            course.setTeacher(resolveTeacher(request.teacherId()));
        }
        course.setTags(resolveTags(request.tagIds()));

        return courseMapper.toDto(courseRepository.save(course));
    }

    @Transactional(readOnly = true)
    public Optional<CourseDto> findCourseById(Long id) {
        return courseRepository.findById(id)
            .map(courseMapper::toDto);
    }

    @Transactional(readOnly = true)
    public List<CourseDto> findAllCourses() {
        return courseRepository.findAll()
            .stream()
            .map(courseMapper::toDto)
            .toList();
    }

    @Transactional
    public CourseDto updateCourse(Long id, UpdateCourseRequest request) {
        CourseEntity course = findCourseEntity(id);
        courseMapper.updateEntity(request, course);
        return courseMapper.toDto(course);
    }

    @Transactional
    public CourseDto replaceCourseCategory(Long id, Long categoryId) {
        CourseEntity course = findCourseEntity(id);
        course.setCategory(categoryId == null ? null : resolveCategory(categoryId));
        return courseMapper.toDto(course);
    }

    @Transactional
    public CourseDto replaceCourseTeacher(Long id, Long teacherId) {
        CourseEntity course = findCourseEntity(id);
        course.setTeacher(teacherId == null ? null : resolveTeacher(teacherId));
        return courseMapper.toDto(course);
    }

    @Transactional
    public CourseDto replaceCourseTags(Long id, Set<Long> tagIds) {
        CourseEntity course = findCourseEntity(id);
        course.getTags().clear();
        course.getTags().addAll(resolveTags(tagIds));
        return courseMapper.toDto(course);
    }

    @Transactional
    public void deleteCourse(Long id) {
        CourseEntity course = findCourseEntity(id);
        if (enrollmentRepository.existsByCourseId(id)) {
            throw new BusinessRuleException("Cannot delete course " + id + ": it has enrollments");
        }
        if (courseReviewRepository.existsByCourseId(id)) {
            throw new BusinessRuleException("Cannot delete course " + id + ": it has reviews");
        }
        courseRepository.delete(course);
    }

    private CourseEntity findCourseEntity(Long id) {
        return courseRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Course not found: " + id));
    }

    private CategoryEntity resolveCategory(Long categoryId) {
        return categoryRepository.findById(categoryId)
            .orElseThrow(() -> new NotFoundException("Category not found: " + categoryId));
    }

    private UserEntity resolveTeacher(Long teacherId) {
        UserEntity teacher = userRepository.findById(teacherId)
            .orElseThrow(() -> new NotFoundException("Teacher not found: " + teacherId));
        if (teacher.getDeletedAt() != null) {
            throw new BusinessRuleException("Teacher " + teacherId + " is deleted");
        }
        if (teacher.getRole() != Role.TEACHER) {
            throw new BusinessRuleException("User " + teacherId + " is not a teacher");
        }
        return teacher;
    }

    private Set<TagEntity> resolveTags(Set<Long> tagIds) {
        if (tagIds == null || tagIds.isEmpty()) {
            return new HashSet<>();
        }
        Set<TagEntity> tags = new HashSet<>(tagRepository.findAllById(tagIds));
        if (tags.size() != tagIds.size()) {
            throw new BusinessRuleException("Some tags were not found: " + tagIds);
        }
        return tags;
    }
}