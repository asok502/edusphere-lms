package com.edusphere.controller;

import com.edusphere.dto.CourseDto;
import com.edusphere.dto.CourseStatsDto;
import com.edusphere.security.UserPrincipal;
import com.edusphere.service.CourseService;
import com.edusphere.service.InstructorService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/instructors/me")
@RequiredArgsConstructor
@PreAuthorize("hasRole('INSTRUCTOR')")
public class InstructorController {

    private final CourseService courseService;
    private final InstructorService instructorService;

    @GetMapping("/courses")
    public ResponseEntity<List<CourseDto>> myCourses(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(courseService.getCoursesByInstructor(principal.getId()));
    }

    @GetMapping("/dashboard")
    public ResponseEntity<List<CourseStatsDto>> dashboard(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(instructorService.getDashboard(principal.getId()));
    }
}
