package com.dfedorino.coursemanagement.repository;

import com.dfedorino.coursemanagement.domain.assignment.AssignmentEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AssignmentRepository extends JpaRepository<AssignmentEntity, Long> {

}