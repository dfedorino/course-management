package com.dfedorino.coursemanagement.mapper;

import com.dfedorino.coursemanagement.domain.category.CategoryEntity;
import com.dfedorino.coursemanagement.dto.category.CategoryDto;
import com.dfedorino.coursemanagement.dto.category.CreateCategoryRequest;
import com.dfedorino.coursemanagement.dto.category.UpdateCategoryRequest;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants.ComponentModel;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = ComponentModel.SPRING,
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface CategoryMapper {

    CategoryDto toDto(CategoryEntity entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    CategoryEntity toEntity(CreateCategoryRequest request);

    void updateEntity(UpdateCategoryRequest request, @MappingTarget CategoryEntity entity);
}
