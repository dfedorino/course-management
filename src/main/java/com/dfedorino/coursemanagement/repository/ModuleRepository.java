package com.dfedorino.coursemanagement.repository;

import com.dfedorino.coursemanagement.domain.module.ModuleEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ModuleRepository extends JpaRepository<ModuleEntity, Long> {
    List<ModuleEntity> findAllByCourseIdOrderByOrderIndexAsc(Long courseId);
}