package com.dfedorino.coursemanagement.repository;

import com.dfedorino.coursemanagement.domain.user.ProfileEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProfileRepository extends JpaRepository<ProfileEntity, Long> {

}