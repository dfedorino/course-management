package com.dfedorino.coursemanagement.repository;

import com.dfedorino.coursemanagement.domain.user.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<UserEntity, Long> {

}