package com.dfedorino.coursemanagement.mapper;

import com.dfedorino.coursemanagement.domain.quiz.QuestionEntity;
import com.dfedorino.coursemanagement.dto.quiz.CreateQuestionRequest;
import com.dfedorino.coursemanagement.dto.quiz.QuestionDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants.ComponentModel;

@Mapper(componentModel = ComponentModel.SPRING)
public interface QuestionMapper {

    @Mapping(source = "quiz.id", target = "quizId")
    @Mapping(source = "answerOptions", target = "options")
    QuestionDto toDto(QuestionEntity entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "quiz", ignore = true)
    @Mapping(target = "answerOptions", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    QuestionEntity toEntity(CreateQuestionRequest request);
}
