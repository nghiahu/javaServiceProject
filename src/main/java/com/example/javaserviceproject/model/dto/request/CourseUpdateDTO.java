package com.example.javaserviceproject.model.dto.request;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class CourseUpdateDTO {
    private String title;
    private String description;
    @Positive
    private Double price;
    @Positive
    private int durationHours;
    private Integer teacherId;
}
