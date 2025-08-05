package com.example.javaserviceproject.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LessonContentPreviewDTO {
    private Integer lessonId;
    private String title;
    private String preview;
}