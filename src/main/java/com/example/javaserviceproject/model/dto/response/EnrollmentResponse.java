package com.example.javaserviceproject.model.dto.response;

import com.example.javaserviceproject.model.entity.StatusEnrollment;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EnrollmentResponse {
    private String courseName;
    private LocalDateTime enrollmentDate;
    private StatusEnrollment status;
    private LocalDateTime completedDate;
    private Double progressPercentage;
}