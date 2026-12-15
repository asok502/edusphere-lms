package com.edusphere.service;

import com.edusphere.dto.EnrollmentDto;
import com.edusphere.dto.EnrollmentMapper;
import com.edusphere.dto.ProgressUpdateRequest;
import com.edusphere.entity.Course;
import com.edusphere.entity.Enrollment;
import com.edusphere.entity.User;
import com.edusphere.exception.ConflictException;
import com.edusphere.exception.ResourceNotFoundException;
import com.edusphere.repository.EnrollmentRepository;
import com.edusphere.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final UserRepository userRepository;
    private final CourseService courseService;

    @Transactional
    public EnrollmentDto enroll(Long courseId, Long studentId) {
        if (enrollmentRepository.existsByStudentIdAndCourseId(studentId, courseId)) {
            throw new ConflictException("You are already enrolled in this course");
        }

        Course course = courseService.findCourse(courseId);
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        Enrollment enrollment = Enrollment.builder()
                .student(student)
                .course(course)
                .progressPercent(0)
                .completed(false)
                .build();
        enrollment = enrollmentRepository.save(enrollment);
        return EnrollmentMapper.toDto(enrollment);
    }

    @Transactional(readOnly = true)
    public List<EnrollmentDto> getEnrollmentsForStudent(Long studentId) {
        return enrollmentRepository.findByStudentId(studentId).stream()
                .map(EnrollmentMapper::toDto)
                .toList();
    }

    @Transactional
    public EnrollmentDto updateProgress(Long enrollmentId, ProgressUpdateRequest request, Long studentId) {
        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment not found"));

        if (!enrollment.getStudent().getId().equals(studentId)) {
            throw new AccessDeniedException("This enrollment does not belong to you");
        }

        if (request.getProgressPercent() != null) {
            enrollment.setProgressPercent(request.getProgressPercent());
        }
        if (request.getCompleted() != null) {
            enrollment.setCompleted(request.getCompleted());
        } else if (enrollment.getProgressPercent() != null && enrollment.getProgressPercent() >= 100) {
            // Reaching 100% implies completion even if the caller didn't say so explicitly.
            enrollment.setCompleted(true);
        }

        return EnrollmentMapper.toDto(enrollment);
    }
}
