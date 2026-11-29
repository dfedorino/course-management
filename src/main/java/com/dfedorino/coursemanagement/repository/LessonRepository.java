package com.dfedorino.coursemanagement.repository;

import com.dfedorino.coursemanagement.domain.module.LessonEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LessonRepository extends JpaRepository<LessonEntity, Long> {
    List<LessonEntity> findAllByModuleIdOrderByOrderIndexAsc(Long moduleId);
}