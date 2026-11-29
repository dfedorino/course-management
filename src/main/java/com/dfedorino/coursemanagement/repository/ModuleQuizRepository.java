package com.dfedorino.coursemanagement.repository;

import com.dfedorino.coursemanagement.domain.quiz.ModuleQuizEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ModuleQuizRepository extends JpaRepository<ModuleQuizEntity, Long> {

}