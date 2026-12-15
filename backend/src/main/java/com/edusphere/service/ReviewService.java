package com.edusphere.service;

import com.edusphere.dto.ReviewCreateRequest;
import com.edusphere.dto.ReviewDto;
import com.edusphere.dto.ReviewMapper;
import com.edusphere.entity.Course;
import com.edusphere.entity.Review;
import com.edusphere.entity.User;
import com.edusphere.exception.ConflictException;
import com.edusphere.exception.ResourceNotFoundException;
import com.edusphere.repository.EnrollmentRepository;
import com.edusphere.repository.ReviewRepository;
import com.edusphere.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final UserRepository userRepository;
    private final CourseService courseService;

    @Transactional(readOnly = true)
    public List<ReviewDto> getReviewsForCourse(Long courseId) {
        return reviewRepository.findByCourseId(courseId).stream()
                .map(ReviewMapper::toDto)
                .toList();
    }

    @Transactional
    public ReviewDto addReview(Long courseId, ReviewCreateRequest request, Long studentId) {
        if (!enrollmentRepository.existsByStudentIdAndCourseId(studentId, courseId)) {
            throw new AccessDeniedException("You must be enrolled in this course to review it");
        }
        if (reviewRepository.existsByStudentIdAndCourseId(studentId, courseId)) {
            throw new ConflictException("You have already reviewed this course");
        }

        Course course = courseService.findCourse(courseId);
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        Review review = Review.builder()
                .course(course)
                .student(student)
                .rating(request.getRating())
                .comment(request.getComment())
                .build();
        review = reviewRepository.save(review);
        return ReviewMapper.toDto(review);
    }
}
