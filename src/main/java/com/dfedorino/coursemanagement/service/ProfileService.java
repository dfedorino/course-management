package com.dfedorino.coursemanagement.service;

import com.dfedorino.coursemanagement.domain.user.ProfileEntity;
import com.dfedorino.coursemanagement.domain.user.UserEntity;
import com.dfedorino.coursemanagement.dto.profile.CreateProfileRequest;
import com.dfedorino.coursemanagement.dto.profile.ProfileDto;
import com.dfedorino.coursemanagement.dto.profile.UpdateProfileRequest;
import com.dfedorino.coursemanagement.service.exception.BusinessRuleException;
import com.dfedorino.coursemanagement.repository.exception.NotFoundException;
import com.dfedorino.coursemanagement.mapper.ProfileMapper;
import com.dfedorino.coursemanagement.repository.ProfileRepository;
import com.dfedorino.coursemanagement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProfileService {

    private final ProfileRepository profileRepository;
    private final UserRepository userRepository;
    private final ProfileMapper profileMapper;

    @Transactional
    public ProfileDto createProfile(Long userId, CreateProfileRequest request) {
        UserEntity user = userRepository.findByIdAndDeletedAtIsNull(userId)
            .orElseThrow(() -> new NotFoundException("User not found: " + userId));

        if (user.getProfile() != null) {
            throw new BusinessRuleException("User " + userId + " already has a profile");
        }

        ProfileEntity profile = profileMapper.toEntity(request);
        profile.setUser(user);
        user.setProfile(profile);
        return profileMapper.toDto(profileRepository.save(profile));
    }

    @Transactional(readOnly = true)
    public Optional<ProfileDto> findProfileByUserId(Long userId) {
        return profileRepository.findByUserIdAndUserDeletedAtIsNull(userId)
            .map(profileMapper::toDto);
    }

    @Transactional
    public ProfileDto updateProfile(Long userId, UpdateProfileRequest request) {
        ProfileEntity profile = profileRepository.findByUserIdAndUserDeletedAtIsNull(userId)
            .orElseThrow(() -> new NotFoundException("Profile for user " + userId + " not found"));
        profileMapper.updateEntity(request, profile);
        return profileMapper.toDto(profile);
    }
}