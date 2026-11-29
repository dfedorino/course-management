package com.dfedorino.coursemanagement.service;

import com.dfedorino.coursemanagement.domain.user.Profile;
import com.dfedorino.coursemanagement.domain.user.UserEntity;
import com.dfedorino.coursemanagement.dto.user.CreateUserRequest;
import com.dfedorino.coursemanagement.dto.user.UpdateUserRequest;
import com.dfedorino.coursemanagement.dto.user.UserDto;
import com.dfedorino.coursemanagement.service.exception.BusinessRuleException;
import com.dfedorino.coursemanagement.repository.exception.NotFoundException;
import com.dfedorino.coursemanagement.mapper.UserMapper;
import com.dfedorino.coursemanagement.repository.UserRepository;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Transactional
    public UserDto createUser(CreateUserRequest request) {
        if (userRepository.existsByEmailAndDeletedAtIsNull(request.email())) {
            throw new BusinessRuleException("User with email already exists: " + request.email());
        }
        UserEntity entity = userMapper.toEntity(request);
        entity.setProfile(new Profile());
        return userMapper.toDto(userRepository.save(entity));
    }

    @Transactional(readOnly = true)
    public Optional<UserDto> findUserById(Long id) {
        return userRepository.findByIdAndDeletedAtIsNull(id)
            .map(userMapper::toDto);
    }

    @Transactional(readOnly = true)
    public Optional<UserDto> findUserByEmail(String email) {
        return userRepository.findByEmailAndDeletedAtIsNull(email)
            .map(userMapper::toDto);
    }

    @Transactional(readOnly = true)
    public List<UserDto> findAllUsers() {
        return userRepository.findAllByDeletedAtIsNull()
            .stream()
            .map(userMapper::toDto)
            .toList();
    }

    @Transactional
    public UserDto updateUser(Long id, UpdateUserRequest request) {
        UserEntity entity = userRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("User not found: " + id));

        if (entity.getDeletedAt() != null) {
            throw new BusinessRuleException("User already deleted: " + id);
        }

        if (request.email() != null && !request.email().equals(entity.getEmail())
            && userRepository.existsByEmailAndDeletedAtIsNull(request.email())) {
            throw new BusinessRuleException("Email already in use: " + request.email());
        }
        userMapper.updateEntity(request, entity);
        return userMapper.toDto(entity);
    }

    @Transactional
    public void deleteUser(Long id) {
        UserEntity entity = userRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("User not found: " + id));
        if (entity.getDeletedAt() != null) {
            throw new BusinessRuleException("User " + id + " is already deleted");
        }
        entity.setDeletedAt(LocalDateTime.now());
    }
}