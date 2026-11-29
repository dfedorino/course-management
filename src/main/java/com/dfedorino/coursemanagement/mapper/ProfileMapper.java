package com.dfedorino.coursemanagement.mapper;

import com.dfedorino.coursemanagement.domain.user.ProfileEntity;
import com.dfedorino.coursemanagement.dto.profile.CreateProfileRequest;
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

    @Mapping(source = "user.id", target = "userId")
    ProfileDto toDto(ProfileEntity entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    ProfileEntity toEntity(CreateProfileRequest request);

    void updateEntity(UpdateProfileRequest request, @MappingTarget ProfileEntity entity);
}