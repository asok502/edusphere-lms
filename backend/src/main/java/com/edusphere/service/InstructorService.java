package com.edusphere.service;

import com.edusphere.dto.CourseStatsDto;
import com.edusphere.repository.CourseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class InstructorService {

    private final CourseRepository courseRepository;

    @Transactional(readOnly = true)
    public List<CourseStatsDto> getDashboard(Long instructorId) {
        return courseRepository.findInstructorDashboardStats(instructorId);
    }
}
