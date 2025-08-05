package com.example.javaserviceproject.model.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class LessonRequestDTO {
    @NotBlank
    private String title;
    @NotBlank
    private String content_url;
    @NotBlank
    private String text_content;
    @Positive
    private int order_index;
}
