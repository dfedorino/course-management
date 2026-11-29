package com.dfedorino.coursemanagement.mapper;

import com.dfedorino.coursemanagement.domain.assignment.SubmissionEntity;
import com.dfedorino.coursemanagement.dto.assignment.SubmissionDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants.ComponentModel;

@Mapper(componentModel = ComponentModel.SPRING)
public interface SubmissionMapper {

    @Mapping(source = "assignment.id", target = "assignmentId")
    @Mapping(source = "assignment.title", target = "assignmentTitle")
    @Mapping(source = "student.id", target = "studentId")
    @Mapping(source = "student.name", target = "studentName")
    SubmissionDto toDto(SubmissionEntity entity);
}