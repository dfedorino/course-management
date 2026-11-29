package com.dfedorino.coursemanagement.repository;

import com.dfedorino.coursemanagement.domain.tag.TagEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TagRepository extends JpaRepository<TagEntity, Long> {

}