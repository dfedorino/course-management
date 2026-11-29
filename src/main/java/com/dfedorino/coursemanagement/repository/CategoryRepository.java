package com.dfedorino.coursemanagement.repository;

import com.dfedorino.coursemanagement.domain.category.CategoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<CategoryEntity, Long> {

}