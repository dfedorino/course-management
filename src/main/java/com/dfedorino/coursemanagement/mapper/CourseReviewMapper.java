package com.dfedorino.coursemanagement.mapper;

import com.dfedorino.coursemanagement.domain.review.CourseReviewEntity;
import com.dfedorino.coursemanagement.dto.review.CourseReviewDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants.ComponentModel;

@Mapper(componentModel = ComponentModel.SPRING)
public interface CourseReviewMapper {

    @Mapping(source = "course.id", target = "courseId")
    @Mapping(source = "course.title", target = "courseTitle")
    @Mapping(source = "student.id", target = "studentId")
    @Mapping(source = "student.name", target = "studentName")
    CourseReviewDto toDto(CourseReviewEntity entity);
}
