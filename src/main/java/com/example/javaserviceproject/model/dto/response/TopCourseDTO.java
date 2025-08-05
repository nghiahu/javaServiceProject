package com.example.javaserviceproject.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TopCourseDTO {
    private Integer courseId;
    private String title;
    private String teacherName;
    private int enrollmentCount;
}