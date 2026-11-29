package com.dfedorino.coursemanagement.mapper;

import com.dfedorino.coursemanagement.domain.tag.TagEntity;
import com.dfedorino.coursemanagement.dto.tag.CreateTagRequest;
import com.dfedorino.coursemanagement.dto.tag.TagDto;
import com.dfedorino.coursemanagement.dto.tag.UpdateTagRequest;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants.ComponentModel;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = ComponentModel.SPRING,
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface TagMapper {

    TagDto toDto(TagEntity entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    TagEntity toEntity(CreateTagRequest request);

    void updateEntity(UpdateTagRequest request, @MappingTarget TagEntity entity);
}
