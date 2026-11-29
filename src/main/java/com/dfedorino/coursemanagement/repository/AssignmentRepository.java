package com.dfedorino.coursemanagement.repository;

import com.dfedorino.coursemanagement.domain.assignment.AssignmentEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AssignmentRepository extends JpaRepository<AssignmentEntity, Long> {

    List<AssignmentEntity> findAllByLessonId(Long lessonId);
}