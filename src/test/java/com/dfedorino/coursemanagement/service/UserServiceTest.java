package com.dfedorino.coursemanagement.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.dfedorino.coursemanagement.domain.user.Role;
import com.dfedorino.coursemanagement.domain.user.UserEntity;
import com.dfedorino.coursemanagement.dto.user.CreateUserRequest;
import com.dfedorino.coursemanagement.dto.user.UpdateUserRequest;
import com.dfedorino.coursemanagement.dto.user.UserDto;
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
class UserServiceTest {

    @Autowired
    UserService userService;
    @Autowired
    TestDataFactory factory;

    @Test
    void createUser_savesUser() {
        UserDto dto = userService.createUser(
            new CreateUserRequest("Alice", "alice@example.com", Role.STUDENT));

        assertThat(dto.id()).isNotNull();
        assertThat(dto.email()).isEqualTo("alice@example.com");
        assertThat(userService.findUserById(dto.id())).isPresent();
    }

    @Test
    void createUser_duplicateEmail_throws() {
        factory.createStudent("dup@example.com");

        assertThatThrownBy(() -> userService.createUser(
            new CreateUserRequest("Bob", "dup@example.com", Role.STUDENT)))
            .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void findUserById_missing_returnsEmpty() {
        assertThat(userService.findUserById(999L)).isEmpty();
    }

    @Test
    void findUserById_deleted_returnsEmpty() {
        UserEntity toBeDeleted = factory.createStudent("deleted@example.com");
        userService.deleteUser(toBeDeleted.getId());
        assertThat(userService.findUserById(toBeDeleted.getId())).isEmpty();
    }

    @Test
    void findUserByEmail_existing_returnsUser() {
        factory.createStudent("find@example.com");
        assertThat(userService.findUserByEmail("find@example.com")).isPresent();
    }

    @Test
    void updateUser_changesFields() {
        var entity = factory.createStudent("upd@example.com");
        UserDto updated = userService.updateUser(entity.getId(),
            new UpdateUserRequest("New Name", null, Role.TEACHER));

        assertThat(updated.name()).isEqualTo("New Name");
        assertThat(updated.email()).isEqualTo("upd@example.com");
        assertThat(updated.role()).isEqualTo(Role.TEACHER);
    }

    @Test
    void updateUser_newEmailAlreadyTaken_throws() {
        var u1 = factory.createStudent("a@example.com");
        factory.createStudent("b@example.com");

        assertThatThrownBy(() -> userService.updateUser(u1.getId(),
            new UpdateUserRequest(null, "b@example.com", null)))
            .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void updateUser_missing_throws() {
        assertThatThrownBy(() -> userService.updateUser(999L,
            new UpdateUserRequest("X", null, null)))
            .isInstanceOf(NotFoundException.class);
    }

    @Test
    void deleteUser_softDeletes_emailFreed() {
        var u = factory.createStudent("soft@example.com");
        userService.deleteUser(u.getId());

        assertThat(userService.findUserByEmail("soft@example.com")).isEmpty();
        assertThat(userService.findAllUsers()).extracting(UserDto::id).doesNotContain(u.getId());

        // email можно переиспользовать
        UserDto newUser = userService.createUser(
            new CreateUserRequest("New", "soft@example.com", Role.STUDENT));
        assertThat(newUser.id()).isNotEqualTo(u.getId());
    }

    @Test
    void deleteUser_alreadyDeleted_throws() {
        var u = factory.createStudent("twice@example.com");
        userService.deleteUser(u.getId());

        assertThatThrownBy(() -> userService.deleteUser(u.getId()))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessageContaining("already deleted");
    }

    @Test
    void updateUser_deletedUser_throws() {
        var u = factory.createStudent("upd-del@example.com");
        userService.deleteUser(u.getId());

        assertThatThrownBy(() -> userService.updateUser(u.getId(),
            new UpdateUserRequest("X", null, null)))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessageContaining("deleted");
    }
}