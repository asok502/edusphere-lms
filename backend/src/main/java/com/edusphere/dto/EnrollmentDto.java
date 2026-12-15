package com.edusphere.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor
public class EnrollmentDto {
    private Long id;
    private Long courseId;
    private String courseTitle;
    private Long studentId;
    private LocalDateTime enrolledAt;
    private Integer progressPercent;
    private boolean completed;
}
