package com.dfedorino.coursemanagement.repository;

import com.dfedorino.coursemanagement.domain.assignment.SubmissionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SubmissionRepository extends JpaRepository<SubmissionEntity, Long> {

}