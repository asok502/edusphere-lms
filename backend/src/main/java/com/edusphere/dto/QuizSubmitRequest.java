package com.edusphere.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class QuizSubmitRequest {

    @NotEmpty
    @Valid
    private List<AnswerSubmission> answers;
}
