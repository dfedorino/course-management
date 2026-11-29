package com.dfedorino.coursemanagement.controller;

import com.dfedorino.coursemanagement.dto.profile.ProfileDto;
import com.dfedorino.coursemanagement.dto.profile.UpdateProfileRequest;
import com.dfedorino.coursemanagement.repository.exception.NotFoundException;
import com.dfedorino.coursemanagement.service.ProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users/{userId}/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService profileService;

    @GetMapping
    public ProfileDto find(@PathVariable Long userId) {
        return profileService.findProfileByUserId(userId)
            .orElseThrow(() -> new NotFoundException("Profile for user " + userId + " not found"));
    }

    @PutMapping
    public ProfileDto update(@PathVariable Long userId,
        @Valid @RequestBody UpdateProfileRequest request) {
        return profileService.updateProfile(userId, request);
    }
}