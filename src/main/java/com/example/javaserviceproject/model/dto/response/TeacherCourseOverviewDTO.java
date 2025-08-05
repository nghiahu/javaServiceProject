package com.example.javaserviceproject.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TeacherCourseOverviewDTO {
    private Integer courseId;
    private String title;
    private String status;
    private LocalDateTime createdAt;
    private int totalEnrollments;
    private int totalLessons;
    private double averageRating;
}