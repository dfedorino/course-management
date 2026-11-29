package com.dfedorino.coursemanagement.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.dfedorino.coursemanagement.domain.user.Role;
import com.dfedorino.coursemanagement.dto.profile.ProfileDto;
import com.dfedorino.coursemanagement.dto.profile.UpdateProfileRequest;
import com.dfedorino.coursemanagement.dto.user.CreateUserRequest;
import com.dfedorino.coursemanagement.dto.user.UserDto;
import com.dfedorino.coursemanagement.repository.exception.NotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ProfileServiceTest {

    @Autowired ProfileService profileService;
    @Autowired UserService userService;

    private UserDto createUser(String email) {
        return userService.createUser(new CreateUserRequest("U", email, Role.STUDENT));
    }

    @Test
    void findProfileByUserId_newUser_returnsEmptyProfile() {
        UserDto user = createUser("p1@example.com");

        assertThat(profileService.findProfileByUserId(user.id()))
            .isPresent()
            .get()
            .satisfies(p -> {
                assertThat(p.userId()).isEqualTo(user.id());
                assertThat(p.bio()).isNull();
                assertThat(p.avatarUrl()).isNull();
            });
    }

    @Test
    void findProfileByUserId_missing_returnsEmpty() {
        assertThat(profileService.findProfileByUserId(999L)).isEmpty();
    }

    @Test
    void findProfileByUserId_deletedUser_returnsEmpty() {
        UserDto user = createUser("p-del@example.com");
        userService.deleteUser(user.id());

        assertThat(profileService.findProfileByUserId(user.id())).isEmpty();
    }

    @Test
    void updateProfile_setsFields() {
        UserDto user = createUser("p2@example.com");

        ProfileDto updated = profileService.updateProfile(user.id(),
            new UpdateProfileRequest("Hello", "http://a.png"));

        assertThat(updated.bio()).isEqualTo("Hello");
        assertThat(updated.avatarUrl()).isEqualTo("http://a.png");
    }

    @Test
    void updateProfile_partialUpdate_nullIgnored() {
        UserDto user = createUser("p3@example.com");
        profileService.updateProfile(user.id(),
            new UpdateProfileRequest("bio", "http://old.png"));

        ProfileDto updated = profileService.updateProfile(user.id(),
            new UpdateProfileRequest("new bio", null));

        assertThat(updated.bio()).isEqualTo("new bio");
        assertThat(updated.avatarUrl()).isEqualTo("http://old.png"); // null ignored
    }

    @Test
    void updateProfile_missing_throws() {
        assertThatThrownBy(() -> profileService.updateProfile(999L,
            new UpdateProfileRequest("x", null)))
            .isInstanceOf(NotFoundException.class);
    }

    @Test
    void updateProfile_deletedUser_throws() {
        UserDto user = createUser("p4@example.com");
        userService.deleteUser(user.id());

        assertThatThrownBy(() -> profileService.updateProfile(user.id(),
            new UpdateProfileRequest("x", null)))
            .isInstanceOf(NotFoundException.class);
    }
}