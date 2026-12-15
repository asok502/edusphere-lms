package com.edusphere.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Builder
@AllArgsConstructor
public class CourseDto {
    private Long id;
    private String title;
    private String description;
    private String category;
    private BigDecimal price;
    private String thumbnailUrl;
    private Long instructorId;
    private String instructorName;
    private LocalDateTime createdAt;
    private boolean published;
    private List<LessonDto> lessons;
    private Double averageRating;
    private long enrollmentCount;
}
