package com.edusphere.service;

import com.edusphere.dto.CourseCreateRequest;
import com.edusphere.dto.CourseDto;
import com.edusphere.dto.CourseMapper;
import com.edusphere.dto.LessonCreateRequest;
import com.edusphere.dto.LessonDto;
import com.edusphere.dto.LessonMapper;
import com.edusphere.entity.Course;
import com.edusphere.entity.Lesson;
import com.edusphere.entity.User;
import com.edusphere.exception.ResourceNotFoundException;
import com.edusphere.repository.CourseRepository;
import com.edusphere.repository.EnrollmentRepository;
import com.edusphere.repository.LessonRepository;
import com.edusphere.repository.ReviewRepository;
import com.edusphere.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CourseService {

    private final CourseRepository courseRepository;
    private final LessonRepository lessonRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public Page<CourseDto> getPublishedCourses(String category, String search, Pageable pageable) {
        return courseRepository.searchPublished(blankToNull(category), blankToNull(search), pageable)
                .map(CourseMapper::toSummaryDto);
    }

    @Transactional(readOnly = true)
    public CourseDto getCourseDetail(Long courseId) {
        Course course = findCourse(courseId);
        List<LessonDto> lessons = lessonRepository.findByCourseIdOrderByOrderIndexAsc(courseId).stream()
                .map(LessonMapper::toDto)
                .toList();
        Double averageRating = reviewRepository.findAverageRatingByCourseId(courseId);
        long enrollmentCount = enrollmentRepository.countByCourseId(courseId);
        return CourseMapper.toDto(course, averageRating, enrollmentCount, lessons);
    }

    @Transactional
    public CourseDto createCourse(CourseCreateRequest request, Long instructorId) {
        User instructor = userRepository.findById(instructorId)
                .orElseThrow(() -> new ResourceNotFoundException("Instructor not found"));

        Course course = Course.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .category(request.getCategory())
                .price(request.getPrice())
                .thumbnailUrl(request.getThumbnailUrl())
                .instructor(instructor)
                .published(true)
                .build();
        course = courseRepository.save(course);
        return CourseMapper.toDto(course, null, 0, List.of());
    }

    @Transactional
    public LessonDto addLesson(Long courseId, LessonCreateRequest request, Long instructorId) {
        Course course = findCourse(courseId);
        requireOwnership(course, instructorId);

        Lesson lesson = Lesson.builder()
                .course(course)
                .title(request.getTitle())
                .content(request.getContent())
                .videoUrl(request.getVideoUrl())
                .orderIndex(request.getOrderIndex())
                .build();
        lesson = lessonRepository.save(lesson);
        return LessonMapper.toDto(lesson);
    }

    @Transactional(readOnly = true)
    public List<CourseDto> getCoursesByInstructor(Long instructorId) {
        return courseRepository.findByInstructorId(instructorId).stream()
                .map(CourseMapper::toSummaryDto)
                .toList();
    }

    Course findCourse(Long courseId) {
        return courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id " + courseId));
    }

    private void requireOwnership(Course course, Long instructorId) {
        if (!course.getInstructor().getId().equals(instructorId)) {
            throw new AccessDeniedException("You do not own this course");
        }
    }

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value;
    }
}
