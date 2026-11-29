package com.dfedorino.coursemanagement.mapper;

import com.dfedorino.coursemanagement.domain.assignment.AssignmentEntity;
import com.dfedorino.coursemanagement.dto.assignment.AssignmentDto;
import com.dfedorino.coursemanagement.dto.assignment.CreateAssignmentRequest;
import com.dfedorino.coursemanagement.dto.assignment.UpdateAssignmentRequest;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants.ComponentModel;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = ComponentModel.SPRING,
    nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface AssignmentMapper {

    @Mapping(source = "lesson.id", target = "lessonId")
    @Mapping(source = "lesson.title", target = "lessonTitle")
    AssignmentDto toDto(AssignmentEntity entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "lesson", ignore = true)
    @Mapping(target = "submissions", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    AssignmentEntity toEntity(CreateAssignmentRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "lesson", ignore = true)
    @Mapping(target = "submissions", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntity(UpdateAssignmentRequest request, @MappingTarget AssignmentEntity entity);
}