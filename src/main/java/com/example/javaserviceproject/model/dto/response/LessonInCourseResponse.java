package com.example.javaserviceproject.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LessonInCourseResponse {
    private Integer lessonId;
    private String title;
    private String content_url;
    private String text_content;
    private int order_index;
}
