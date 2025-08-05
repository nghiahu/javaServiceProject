package com.example.javaserviceproject.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LessonInfoResponse {
    private Integer lesson_id;
    private String title;
    private String course_title;
    private String  content_url;
    private String text_content;
    private Integer order_index;
}
