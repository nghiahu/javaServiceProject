package com.example.javaserviceproject.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class StudentProgressDTO {
    private Integer courseId;
    private String courseTitle;
    private LocalDateTime enrollmentDate;
    private LocalDateTime completedDate;
    private int totalLessons;
    private int completedLessons;
    private double progressPercent;
}