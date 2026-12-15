package com.edusphere.dto;

import com.edusphere.entity.Lesson;

public final class LessonMapper {

    private LessonMapper() {
    }

    public static LessonDto toDto(Lesson lesson) {
        return LessonDto.builder()
                .id(lesson.getId())
                .title(lesson.getTitle())
                .content(lesson.getContent())
                .videoUrl(lesson.getVideoUrl())
                .orderIndex(lesson.getOrderIndex())
                .build();
    }
}
