package com.edusphere.service;

import com.edusphere.entity.Course;
import com.edusphere.entity.Enrollment;
import com.edusphere.entity.Role;
import com.edusphere.entity.User;
import com.edusphere.exception.ConflictException;
import com.edusphere.repository.EnrollmentRepository;
import com.edusphere.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EnrollmentServiceTest {

    @Mock
    private EnrollmentRepository enrollmentRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private CourseService courseService;

    @InjectMocks
    private EnrollmentService enrollmentService;

    private User student;
    private Course course;

    @BeforeEach
    void setUp() {
        student = User.builder().id(1L).name("Aisha Khan").email("aisha@example.com").role(Role.STUDENT).build();
        course = Course.builder().id(10L).title("Full-Stack Web Development").price(new BigDecimal("49.99")).build();
    }

    @Test
    void enrollSucceedsWhenNoExistingEnrollment() {
        when(enrollmentRepository.existsByStudentIdAndCourseId(1L, 10L)).thenReturn(false);
        when(courseService.findCourse(10L)).thenReturn(course);
        when(userRepository.findById(1L)).thenReturn(Optional.of(student));
        when(enrollmentRepository.save(any(Enrollment.class))).thenAnswer(invocation -> {
            Enrollment e = invocation.getArgument(0);
            e.setId(100L);
            e.setEnrolledAt(java.time.LocalDateTime.now());
            return e;
        });

        var result = enrollmentService.enroll(10L, 1L);

        assertThat(result.getCourseId()).isEqualTo(10L);
        assertThat(result.getStudentId()).isEqualTo(1L);
        assertThat(result.getProgressPercent()).isZero();
        assertThat(result.isCompleted()).isFalse();
        verify(enrollmentRepository).save(any(Enrollment.class));
    }

    @Test
    void enrollRejectsDuplicateEnrollment() {
        when(enrollmentRepository.existsByStudentIdAndCourseId(1L, 10L)).thenReturn(true);

        assertThatThrownBy(() -> enrollmentService.enroll(10L, 1L))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("already enrolled");

        verify(enrollmentRepository, never()).save(any());
        verifyNoInteractions(courseService);
    }
}
