package com.edusphere.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
@AllArgsConstructor
public class QuizDto {
    private Long id;
    private Long courseId;
    private String title;
    private List<QuestionDto> questions;
}
