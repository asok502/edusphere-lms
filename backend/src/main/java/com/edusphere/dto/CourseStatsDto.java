package com.edusphere.dto;

import lombok.Getter;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Getter
public class CourseStatsDto {

    private final Long courseId;
    private final String courseTitle;
    private final BigDecimal price;
    private final long enrollmentCount;
    private final Double averageRating;

    // Constructor shape has to match the JPQL "new com.edusphere.dto.CourseStatsDto(...)"
    // expression in CourseRepository exactly - Hibernate picks it reflectively.
    public CourseStatsDto(Long courseId, String courseTitle, BigDecimal price, Long enrollmentCount, Double averageRating) {
        this.courseId = courseId;
        this.courseTitle = courseTitle;
        this.price = price;
        this.enrollmentCount = enrollmentCount == null ? 0 : enrollmentCount;
        this.averageRating = averageRating;
    }

    public BigDecimal getRevenueEstimate() {
        if (price == null) {
            return BigDecimal.ZERO;
        }
        return price.multiply(BigDecimal.valueOf(enrollmentCount)).setScale(2, RoundingMode.HALF_UP);
    }
}
