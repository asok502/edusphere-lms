package com.edusphere.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

// Deliberately has no correctOption field - that's the whole point of this DTO existing
// separately from the Question entity.
@Getter
@Builder
@AllArgsConstructor
public class QuestionDto {
    private Long id;
    private String text;
    private String optionA;
    private String optionB;
    private String optionC;
    private String optionD;
}
