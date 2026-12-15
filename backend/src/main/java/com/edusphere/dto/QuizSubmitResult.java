package com.edusphere.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor
public class QuizSubmitResult {
    private Long quizId;
    private int score;
    private int totalQuestions;
    private LocalDateTime submittedAt;
}
