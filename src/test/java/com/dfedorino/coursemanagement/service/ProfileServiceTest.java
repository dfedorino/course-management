package com.dfedorino.coursemanagement.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.dfedorino.coursemanagement.dto.profile.CreateProfileRequest;
import com.dfedorino.coursemanagement.dto.profile.ProfileDto;
import com.dfedorino.coursemanagement.dto.profile.UpdateProfileRequest;
import com.dfedorino.coursemanagement.repository.exception.NotFoundException;
import com.dfedorino.coursemanagement.service.exception.BusinessRuleException;
import com.dfedorino.coursemanagement.util.TestDataFactory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ProfileServiceTest {

    @Autowired
    ProfileService profileService;
    @Autowired
    UserService userService;
    @Autowired
    TestDataFactory factory;

    @Test
    void createProfile_savesProfile() {
        var user = factory.createStudent("profile@example.com");

        ProfileDto dto = profileService.createProfile(user.getId(),
            new CreateProfileRequest("Hello", "https://example.com/a.png"));

        assertThat(dto.id()).isNotNull();
        assertThat(dto.userId()).isEqualTo(user.getId());
        assertThat(dto.bio()).isEqualTo("Hello");
        assertThat(profileService.findProfileByUserId(user.getId())).isPresent();
    }

    @Test
    void createProfile_missingUser_throws() {
        assertThatThrownBy(() -> profileService.createProfile(999L,
            new CreateProfileRequest("x", null)))
            .isInstanceOf(NotFoundException.class);
    }

    @Test
    void createProfile_alreadyExists_throws() {
        var user = factory.createStudent("dup-profile@example.com");
        profileService.createProfile(user.getId(), new CreateProfileRequest("a", null));

        assertThatThrownBy(() -> profileService.createProfile(user.getId(),
            new CreateProfileRequest("b", null)))
            .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void createProfile_deletedUser_throws() {
        var user = factory.createStudent("del-user@example.com");
        userService.deleteUser(user.getId());

        assertThatThrownBy(() -> profileService.createProfile(user.getId(),
            new CreateProfileRequest("x", null)))
            .isInstanceOf(NotFoundException.class);
    }

    @Test
    void findProfileByUserId_missing_returnsEmpty() {
        var user = factory.createStudent("no-profile@example.com");
        assertThat(profileService.findProfileByUserId(user.getId())).isEmpty();
    }

    @Test
    void findProfileByUserId_deletedUser_returnsEmpty() {
        var user = factory.createStudent("del-prof@example.com");
        profileService.createProfile(user.getId(), new CreateProfileRequest("x", null));
        userService.deleteUser(user.getId());

        assertThat(profileService.findProfileByUserId(user.getId())).isEmpty();
    }

    @Test
    void updateProfile_changesFields() {
        var user = factory.createStudent("upd-profile@example.com");
        profileService.createProfile(user.getId(),
            new CreateProfileRequest("old", "https://old.png"));

        ProfileDto updated = profileService.updateProfile(user.getId(),
            new UpdateProfileRequest("new", null));

        assertThat(updated.bio()).isEqualTo("new");
        assertThat(updated.avatarUrl()).isEqualTo("https://old.png"); // null ignored
    }

    @Test
    void updateProfile_missing_throws() {
        var user = factory.createStudent("no-upd@example.com");
        assertThatThrownBy(() -> profileService.updateProfile(user.getId(),
            new UpdateProfileRequest("x", null)))
            .isInstanceOf(NotFoundException.class);
    }
}