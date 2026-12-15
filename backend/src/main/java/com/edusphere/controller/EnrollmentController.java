package com.edusphere.controller;

import com.edusphere.dto.EnrollmentDto;
import com.edusphere.dto.ProgressUpdateRequest;
import com.edusphere.security.UserPrincipal;
import com.edusphere.service.EnrollmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/enrollments")
@RequiredArgsConstructor
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    @PatchMapping("/{id}/progress")
    public ResponseEntity<EnrollmentDto> updateProgress(@PathVariable Long id,
                                                          @Valid @RequestBody ProgressUpdateRequest request,
                                                          @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(enrollmentService.updateProgress(id, request, principal.getId()));
    }
}
