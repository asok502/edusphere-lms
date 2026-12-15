package com.edusphere.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LessonCreateRequest {

    @NotBlank
    private String title;

    @NotBlank
    private String content;

    private String videoUrl;

    private Integer orderIndex;
}
