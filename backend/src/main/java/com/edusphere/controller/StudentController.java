package com.edusphere.controller;

import com.edusphere.dto.EnrollmentDto;
import com.edusphere.security.UserPrincipal;
import com.edusphere.service.EnrollmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/students/me")
@RequiredArgsConstructor
@PreAuthorize("hasRole('STUDENT')")
public class StudentController {

    private final EnrollmentService enrollmentService;

    @GetMapping("/enrollments")
    public ResponseEntity<List<EnrollmentDto>> myEnrollments(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(enrollmentService.getEnrollmentsForStudent(principal.getId()));
    }
}
