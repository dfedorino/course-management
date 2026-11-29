package com.dfedorino.coursemanagement.util;

import com.dfedorino.coursemanagement.domain.user.ProfileEntity;
import com.dfedorino.coursemanagement.domain.user.Role;
import com.dfedorino.coursemanagement.domain.user.UserEntity;
import com.dfedorino.coursemanagement.repository.ProfileRepository;
import com.dfedorino.coursemanagement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TestDataFactory {

    private final UserRepository userRepository;
    private final ProfileRepository profileRepository;

    public UserEntity createStudent(String email) {
        UserEntity user = new UserEntity();
        user.setName("Test Student");
        user.setEmail(email);
        user.setRole(Role.STUDENT);
        return userRepository.save(user);
    }

    public UserEntity createTeacher(String email) {
        UserEntity user = new UserEntity();
        user.setName("Test Teacher");
        user.setEmail(email);
        user.setRole(Role.TEACHER);
        return userRepository.save(user);
    }

    public ProfileEntity createProfileFor(UserEntity user) {
        ProfileEntity profile = new ProfileEntity();
        profile.setBio("Test bio");
        profile.setAvatarUrl("https://example.com/avatar.png");
        profile.setUser(user);
        return profileRepository.save(profile);
    }
}