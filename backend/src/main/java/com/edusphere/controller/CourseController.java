package com.edusphere.controller;

import com.edusphere.dto.CourseCreateRequest;
import com.edusphere.dto.CourseDto;
import com.edusphere.dto.EnrollmentDto;
import com.edusphere.dto.LessonCreateRequest;
import com.edusphere.dto.LessonDto;
import com.edusphere.dto.QuizDto;
import com.edusphere.dto.ReviewCreateRequest;
import com.edusphere.dto.ReviewDto;
import com.edusphere.security.UserPrincipal;
import com.edusphere.service.CourseService;
import com.edusphere.service.EnrollmentService;
import com.edusphere.service.QuizService;
import com.edusphere.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/courses")
@RequiredArgsConstructor
public class CourseController {

    private final CourseService courseService;
    private final EnrollmentService enrollmentService;
    private final QuizService quizService;
    private final ReviewService reviewService;

    @GetMapping
    public ResponseEntity<Page<CourseDto>> listCourses(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String search,
            Pageable pageable) {
        return ResponseEntity.ok(courseService.getPublishedCourses(category, search, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CourseDto> getCourse(@PathVariable Long id) {
        return ResponseEntity.ok(courseService.getCourseDetail(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('INSTRUCTOR')")
    public ResponseEntity<CourseDto> createCourse(@Valid @RequestBody CourseCreateRequest request,
                                                   @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(courseService.createCourse(request, principal.getId()));
    }

    @PostMapping("/{id}/lessons")
    @PreAuthorize("hasRole('INSTRUCTOR')")
    public ResponseEntity<LessonDto> addLesson(@PathVariable Long id,
                                                @Valid @RequestBody LessonCreateRequest request,
                                                @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(courseService.addLesson(id, request, principal.getId()));
    }

    @PostMapping("/{id}/enroll")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<EnrollmentDto> enroll(@PathVariable Long id,
                                                 @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(enrollmentService.enroll(id, principal.getId()));
    }

    @GetMapping("/{id}/quiz")
    public ResponseEntity<QuizDto> getQuiz(@PathVariable Long id) {
        return ResponseEntity.ok(quizService.getQuizForCourse(id));
    }

    @GetMapping("/{id}/reviews")
    public ResponseEntity<List<ReviewDto>> getReviews(@PathVariable Long id) {
        return ResponseEntity.ok(reviewService.getReviewsForCourse(id));
    }

    @PostMapping("/{id}/reviews")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ReviewDto> addReview(@PathVariable Long id,
                                                @Valid @RequestBody ReviewCreateRequest request,
                                                @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reviewService.addReview(id, request, principal.getId()));
    }
}
