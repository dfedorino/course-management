package com.dfedorino.coursemanagement.repository;

import com.dfedorino.coursemanagement.domain.assignment.SubmissionEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SubmissionRepository extends JpaRepository<SubmissionEntity, Long> {

    List<SubmissionEntity> findAllByAssignmentIdAndStudentDeletedAtIsNull(Long assignmentId);

    List<SubmissionEntity> findAllByStudentIdAndStudentDeletedAtIsNull(Long studentId);

    boolean existsByStudentIdAndAssignmentId(Long studentId, Long assignmentId);
}