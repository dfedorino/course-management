package com.dfedorino.coursemanagement.repository;

import com.dfedorino.coursemanagement.domain.user.UserEntity;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<UserEntity, Long> {

    Optional<UserEntity> findByEmailAndDeletedAtIsNull(String email);

    boolean existsByEmailAndDeletedAtIsNull(String email);

    List<UserEntity> findAllByDeletedAtIsNull();

    Optional<UserEntity> findByIdAndDeletedAtIsNull(Long id);
}