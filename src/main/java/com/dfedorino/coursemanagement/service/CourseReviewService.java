package com.dfedorino.coursemanagement.service;

import com.dfedorino.coursemanagement.domain.course.CourseEntity;
import com.dfedorino.coursemanagement.domain.review.CourseReviewEntity;
import com.dfedorino.coursemanagement.domain.user.Role;
import com.dfedorino.coursemanagement.domain.user.UserEntity;
import com.dfedorino.coursemanagement.dto.review.CourseReviewDto;
import com.dfedorino.coursemanagement.dto.review.CreateCourseReviewRequest;
import com.dfedorino.coursemanagement.dto.review.UpdateCourseReviewRequest;
import com.dfedorino.coursemanagement.service.exception.BusinessRuleException;
import com.dfedorino.coursemanagement.repository.exception.NotFoundException;
import com.dfedorino.coursemanagement.mapper.CourseReviewMapper;
import com.dfedorino.coursemanagement.repository.CourseRepository;
import com.dfedorino.coursemanagement.repository.CourseReviewRepository;
import com.dfedorino.coursemanagement.repository.EnrollmentRepository;
import com.dfedorino.coursemanagement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CourseReviewService {

    private final CourseReviewRepository courseReviewRepository;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final CourseReviewMapper courseReviewMapper;

    @Transactional
    public CourseReviewDto createReview(CreateCourseReviewRequest request) {
        UserEntity student = userRepository.findById(request.studentId())
            .orElseThrow(() -> new NotFoundException("Student not found: " + request.studentId()));
        if (student.getDeletedAt() != null) {
            throw new BusinessRuleException("Student " + request.studentId() + " is deleted");
        }
        if (student.getRole() != Role.STUDENT) {
            throw new BusinessRuleException("User " + request.studentId() + " is not a student");
        }

        CourseEntity course = courseRepository.findById(request.courseId())
            .orElseThrow(() -> new NotFoundException("Course not found: " + request.courseId()));

        if (!enrollmentRepository.existsByUserIdAndCourseId(student.getId(), course.getId())) {
            throw new BusinessRuleException(
                "Student " + student.getId() + " is not enrolled in course " + course.getId());
        }

        if (courseReviewRepository.existsByStudentIdAndCourseId(student.getId(), course.getId())) {
            throw new BusinessRuleException(
                "Student " + student.getId() + " already reviewed course " + course.getId());
        }

        validateRating(request.rating());

        CourseReviewEntity review = new CourseReviewEntity();
        review.setCourse(course);
        review.setStudent(student);
        review.setRating(request.rating());
        review.setComment(request.comment());

        return courseReviewMapper.toDto(courseReviewRepository.save(review));
    }

    @Transactional(readOnly = true)
    public Optional<CourseReviewDto> findReviewById(Long id) {
        return courseReviewRepository.findById(id).map(courseReviewMapper::toDto);
    }

    @Transactional(readOnly = true)
    public List<CourseReviewDto> findReviewsByCourseId(Long courseId) {
        return courseReviewRepository.findAllByCourseIdAndStudentDeletedAtIsNull(courseId).stream()
            .map(courseReviewMapper::toDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<CourseReviewDto> findReviewsByStudentId(Long studentId) {
        return courseReviewRepository.findAllByStudentIdAndStudentDeletedAtIsNull(studentId).stream()
            .map(courseReviewMapper::toDto)
            .toList();
    }

    @Transactional
    public CourseReviewDto updateReview(Long id, UpdateCourseReviewRequest request) {
        CourseReviewEntity review = findReviewEntity(id);

        if (request.rating() != null) {
            validateRating(request.rating());
            review.setRating(request.rating());
        }
        if (request.comment() != null) {
            review.setComment(request.comment());
        }

        return courseReviewMapper.toDto(review);
    }

    @Transactional
    public void deleteReview(Long id) {
        CourseReviewEntity review = findReviewEntity(id);
        courseReviewRepository.delete(review);
    }

    private CourseReviewEntity findReviewEntity(Long id) {
        return courseReviewRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Review not found: " + id));
    }

    private void validateRating(Integer rating) {
        if (rating == null) {
            throw new BusinessRuleException("Rating must not be null");
        }
        if (rating < 1 || rating > 5) {
            throw new BusinessRuleException("Rating must be between 1 and 5, got: " + rating);
        }
    }
}