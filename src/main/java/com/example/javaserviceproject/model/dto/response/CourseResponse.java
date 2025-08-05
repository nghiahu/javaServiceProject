package com.example.javaserviceproject.model.dto.response;

import com.example.javaserviceproject.model.entity.StatusCourse;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CourseResponse {
    Integer CourseId;
    String title;
    String description;
    String Teacher_charge;
    Double price;
    int duration_hours;
    StatusCourse status;
}
