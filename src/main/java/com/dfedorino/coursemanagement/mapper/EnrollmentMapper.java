package com.dfedorino.coursemanagement.mapper;

import com.dfedorino.coursemanagement.domain.course.EnrollmentEntity;
import com.dfedorino.coursemanagement.dto.enrollment.EnrollmentDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants.ComponentModel;

@Mapper(componentModel = ComponentModel.SPRING)
public interface EnrollmentMapper {

    @Mapping(source = "user.id", target = "studentId")
    @Mapping(source = "user.name", target = "studentName")
    @Mapping(source = "course.id", target = "courseId")
    @Mapping(source = "course.title", target = "courseTitle")
    EnrollmentDto toDto(EnrollmentEntity entity);
}