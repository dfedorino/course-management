package com.dfedorino.coursemanagement.dto.lesson;

public record UpdateLessonRequest(
    String title,
    Integer orderIndex,
    String content,
    String videoUrl
) {}