package com.edusphere.dto;

import com.edusphere.entity.Course;

import java.util.Collections;
import java.util.List;

public final class CourseMapper {

    private CourseMapper() {
    }

    public static CourseDto toDto(Course course, Double averageRating, long enrollmentCount, List<LessonDto> lessons) {
        return CourseDto.builder()
                .id(course.getId())
                .title(course.getTitle())
                .description(course.getDescription())
                .category(course.getCategory())
                .price(course.getPrice())
                .thumbnailUrl(course.getThumbnailUrl())
                .instructorId(course.getInstructor().getId())
                .instructorName(course.getInstructor().getName())
                .createdAt(course.getCreatedAt())
                .published(course.isPublished())
                .lessons(lessons == null ? Collections.emptyList() : lessons)
                .averageRating(averageRating)
                .enrollmentCount(enrollmentCount)
                .build();
    }

    // List views skip lessons/rating lookups per-row to keep the catalogue endpoint cheap.
    public static CourseDto toSummaryDto(Course course) {
        return toDto(course, null, 0, Collections.emptyList());
    }
}
