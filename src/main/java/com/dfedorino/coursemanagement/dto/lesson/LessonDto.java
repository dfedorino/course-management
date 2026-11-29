package com.dfedorino.coursemanagement.dto.lesson;

public record LessonDto(
    Long id,
    Long moduleId,
    String moduleTitle,
    String title,
    Integer orderIndex,
    String content,
    String videoUrl
) {}