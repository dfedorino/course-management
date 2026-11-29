package com.dfedorino.coursemanagement.repository;

import com.dfedorino.coursemanagement.domain.tag.TagEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TagRepository extends JpaRepository<TagEntity, Long> {

    Optional<TagEntity> findByName(String name);

    boolean existsByName(String name);
}