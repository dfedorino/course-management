package com.dfedorino.coursemanagement.mapper;

import com.dfedorino.coursemanagement.domain.quiz.CourseQuizEntity;
import com.dfedorino.coursemanagement.domain.quiz.LessonQuizEntity;
import com.dfedorino.coursemanagement.domain.quiz.ModuleQuizEntity;
import com.dfedorino.coursemanagement.domain.quiz.QuizEntity;
import com.dfedorino.coursemanagement.dto.quiz.QuizDto;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants.ComponentModel;

@Mapper(componentModel = ComponentModel.SPRING)
public interface QuizMapper {

    default QuizDto toDto(QuizEntity entity) {
        if (entity == null) {
            return null;
        }

        Long lessonId = null, moduleId = null, courseId = null;
        String type;

        switch (entity) {
            case LessonQuizEntity lq -> {
                lessonId = lq.getLesson().getId();
                type = "LESSON";
            }
            case ModuleQuizEntity mq -> {
                moduleId = mq.getModule().getId();
                type = "MODULE";
            }
            case CourseQuizEntity cq -> {
                courseId = cq.getCourse().getId();
                type = "COURSE";
            }
            default -> throw new IllegalStateException("Unknown quiz type: " + entity.getClass());
        }

        return new QuizDto(entity.getId(), entity.getTitle(), entity.getTimeLimit(),
            type, lessonId, moduleId, courseId);
    }
}