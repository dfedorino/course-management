package com.dfedorino.coursemanagement.dto.lesson;

public record CreateLessonRequest(
    Long moduleId,
    String title,
    Integer orderIndex,
    String content,
    String videoUrl
) {}