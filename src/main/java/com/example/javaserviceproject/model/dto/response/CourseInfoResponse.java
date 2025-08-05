package com.example.javaserviceproject.model.dto.response;

import com.example.javaserviceproject.model.entity.StatusCourse;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CourseInfoResponse {
    private Integer id;
    private String title;
    private String description;
    private String Teacher;
    private Double price;
    private int duration;
    private StatusCourse status;
    private List<LessonInCourseResponse> lessons;
}
