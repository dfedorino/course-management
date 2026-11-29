package com.dfedorino.coursemanagement.mapper;

import com.dfedorino.coursemanagement.domain.quiz.QuizSubmissionEntity;
import com.dfedorino.coursemanagement.dto.quiz.QuizSubmissionDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants.ComponentModel;

@Mapper(componentModel = ComponentModel.SPRING)
public interface QuizSubmissionMapper {

    @Mapping(source = "quiz.id", target = "quizId")
    @Mapping(source = "quiz.title", target = "quizTitle")
    @Mapping(source = "student.id", target = "studentId")
    @Mapping(source = "student.name", target = "studentName")
    QuizSubmissionDto toDto(QuizSubmissionEntity entity);
}