package com.dfedorino.coursemanagement.mapper;

import com.dfedorino.coursemanagement.domain.user.UserEntity;
import com.dfedorino.coursemanagement.dto.user.CreateUserRequest;
import com.dfedorino.coursemanagement.dto.user.UpdateUserRequest;
import com.dfedorino.coursemanagement.dto.user.UserDto;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants.ComponentModel;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = ComponentModel.SPRING,
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface UserMapper {

    UserDto toDto(UserEntity entity);

    UserEntity toEntity(CreateUserRequest request);

    void updateEntity(UpdateUserRequest request, @MappingTarget UserEntity entity);
}