package com.ecommerce.user.service;

import com.ecommerce.common.exception.ResourceNotFoundException;
import com.ecommerce.user.dto.UpdateProfileRequest;
import com.ecommerce.user.dto.UserProfileDto;
import com.ecommerce.user.entity.UserProfile;
import com.ecommerce.user.mapper.UserProfileMapper;
import com.ecommerce.user.repository.UserProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserProfileService {

    private final UserProfileRepository profileRepository;
    private final UserProfileMapper profileMapper;

    public UserProfileDto getProfile(Long userId) {
        UserProfile profile = profileRepository.findByUserId(userId)
                .orElseGet(() -> createDefaultProfile(userId));
        return profileMapper.toDto(profile);
    }

    @Transactional
    public UserProfileDto updateProfile(Long userId, UpdateProfileRequest request) {
        UserProfile profile = profileRepository.findByUserId(userId)
                .orElseGet(() -> createDefaultProfile(userId));
        profileMapper.updateEntity(request, profile);
        profile = profileRepository.save(profile);
        return profileMapper.toDto(profile);
    }

    private UserProfile createDefaultProfile(Long userId) {
        UserProfile profile = UserProfile.builder().userId(userId).build();
        return profileRepository.save(profile);
    }
}