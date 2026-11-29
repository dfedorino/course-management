package com.dfedorino.coursemanagement.mapper;

import com.dfedorino.coursemanagement.domain.user.Profile;
import com.dfedorino.coursemanagement.domain.user.UserEntity;
import com.dfedorino.coursemanagement.dto.profile.ProfileDto;
import com.dfedorino.coursemanagement.dto.profile.UpdateProfileRequest;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants.ComponentModel;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = ComponentModel.SPRING,
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface ProfileMapper {

    @Mapping(source = "id", target = "userId")
    @Mapping(source = "profile.bio", target = "bio")
    @Mapping(source = "profile.avatarUrl", target = "avatarUrl")
    ProfileDto toDto(UserEntity user);

    void updateProfile(UpdateProfileRequest request, @MappingTarget Profile profile);
}