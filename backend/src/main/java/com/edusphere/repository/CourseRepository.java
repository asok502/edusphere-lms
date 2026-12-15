package com.edusphere.repository;

import com.edusphere.dto.CourseStatsDto;
import com.edusphere.entity.Course;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CourseRepository extends JpaRepository<Course, Long> {

    List<Course> findByInstructorId(Long instructorId);

    List<Course> findByCategoryAndPublishedTrue(String category);

    // Backs the public course catalogue - category and search are both optional (null = "no filter").
    @Query("SELECT c FROM Course c WHERE c.published = true "
            + "AND (:category IS NULL OR LOWER(c.category) = LOWER(:category)) "
            + "AND (:search IS NULL OR LOWER(c.title) LIKE LOWER(CONCAT('%', :search, '%')) "
            + "     OR LOWER(c.description) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Course> searchPublished(@Param("category") String category, @Param("search") String search, Pageable pageable);

    // Instructor dashboard: enrollment count, average rating and revenue inputs per course, in one round trip.
    @Query("SELECT new com.edusphere.dto.CourseStatsDto(c.id, c.title, c.price, "
            + "COUNT(DISTINCT e.id), AVG(r.rating)) "
            + "FROM Course c "
            + "LEFT JOIN Enrollment e ON e.course = c "
            + "LEFT JOIN Review r ON r.course = c "
            + "WHERE c.instructor.id = :instructorId "
            + "GROUP BY c.id, c.title, c.price")
    List<CourseStatsDto> findInstructorDashboardStats(@Param("instructorId") Long instructorId);
}
