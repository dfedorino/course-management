package com.dfedorino.coursemanagement.mapper;

import com.dfedorino.coursemanagement.domain.quiz.AnswerOptionEntity;
import com.dfedorino.coursemanagement.dto.quiz.AnswerOptionDto;
import com.dfedorino.coursemanagement.dto.quiz.CreateAnswerOptionRequest;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants.ComponentModel;

@Mapper(componentModel = ComponentModel.SPRING)
public interface AnswerOptionMapper {

    @Mapping(source = "question.id", target = "questionId")
    AnswerOptionDto toDto(AnswerOptionEntity entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "question", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    AnswerOptionEntity toEntity(CreateAnswerOptionRequest request);
}