package com.edusphere.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor
public class ReviewDto {
    private Long id;
    private Long courseId;
    private Long studentId;
    private String studentName;
    private int rating;
    private String comment;
    private LocalDateTime createdAt;
}
