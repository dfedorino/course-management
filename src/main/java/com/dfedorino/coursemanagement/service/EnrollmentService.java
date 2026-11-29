package com.dfedorino.coursemanagement.service;

import com.dfedorino.coursemanagement.domain.course.CourseEntity;
import com.dfedorino.coursemanagement.domain.course.EnrollmentEntity;
import com.dfedorino.coursemanagement.domain.course.EnrollmentStatus;
import com.dfedorino.coursemanagement.domain.user.Role;
import com.dfedorino.coursemanagement.domain.user.UserEntity;
import com.dfedorino.coursemanagement.dto.enrollment.EnrollmentDto;
import com.dfedorino.coursemanagement.service.exception.BusinessRuleException;
import com.dfedorino.coursemanagement.repository.exception.NotFoundException;
import com.dfedorino.coursemanagement.mapper.EnrollmentMapper;
import com.dfedorino.coursemanagement.repository.CourseRepository;
import com.dfedorino.coursemanagement.repository.EnrollmentRepository;
import com.dfedorino.coursemanagement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentMapper enrollmentMapper;

    @Transactional
    public EnrollmentDto enrollStudent(Long studentId, Long courseId) {
        UserEntity student = userRepository.findByIdAndDeletedAtIsNull(studentId)
            .orElseThrow(() -> new NotFoundException("Student not found: " + studentId));
        if (student.getRole() != Role.STUDENT) {
            throw new BusinessRuleException("User " + studentId + " is not a student");
        }

        CourseEntity course = courseRepository.findById(courseId)
            .orElseThrow(() -> new NotFoundException("Course not found: " + courseId));

        if (enrollmentRepository.existsByUserIdAndCourseId(studentId, courseId)) {
            throw new BusinessRuleException(
                "Student " + studentId + " is already enrolled in course " + courseId);
        }

        EnrollmentEntity enrollment = new EnrollmentEntity();
        enrollment.setUser(student);
        enrollment.setCourse(course);
        enrollment.setStatus(EnrollmentStatus.ACTIVE);
        enrollment.setEnrollDate(LocalDateTime.now());

        student.getEnrollments().add(enrollment);
        course.getEnrollments().add(enrollment);

        return enrollmentMapper.toDto(enrollmentRepository.save(enrollment));
    }

    @Transactional(readOnly = true)
    public Optional<EnrollmentDto> findEnrollmentById(Long id) {
        return enrollmentRepository.findById(id)
            .map(enrollmentMapper::toDto);
    }

    @Transactional(readOnly = true)
    public List<EnrollmentDto> findEnrollmentsByStudentId(Long studentId) {
        return enrollmentRepository.findAllByUserIdAndUserDeletedAtIsNull(studentId)
            .stream()
            .map(enrollmentMapper::toDto)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<EnrollmentDto> findEnrollmentsByCourseId(Long courseId) {
        return enrollmentRepository.findAllByCourseId(courseId)
            .stream()
            .map(enrollmentMapper::toDto)
            .toList();
    }

    @Transactional
    public EnrollmentDto completeEnrollment(Long id) {
        EnrollmentEntity enrollment = findEnrollmentEntity(id);
        if (enrollment.getStatus() != EnrollmentStatus.ACTIVE) {
            throw new BusinessRuleException(
                "Only ACTIVE enrollment can be completed, current: " + enrollment.getStatus());
        }
        enrollment.setStatus(EnrollmentStatus.COMPLETED);
        return enrollmentMapper.toDto(enrollment);
    }

    @Transactional
    public EnrollmentDto cancelEnrollment(Long id) {
        EnrollmentEntity enrollment = findEnrollmentEntity(id);
        if (enrollment.getStatus() == EnrollmentStatus.CANCELLED) {
            throw new BusinessRuleException("Enrollment " + id + " is already cancelled");
        }
        enrollment.setStatus(EnrollmentStatus.CANCELLED);
        return enrollmentMapper.toDto(enrollment);
    }

    private EnrollmentEntity findEnrollmentEntity(Long id) {
        return enrollmentRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Enrollment not found: " + id));
    }
}