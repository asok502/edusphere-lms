package com.edusphere.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AnswerSubmission {

    @NotNull
    private Long questionId;

    @Pattern(regexp = "[A-Da-d]", message = "selectedOption must be one of A, B, C, D")
    private String selectedOption;
}
