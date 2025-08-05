package com.example.javaserviceproject.model.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

@Data
public class ReviewRequestDTO {
    @Min(1)
    @Max(5)
    private int rating;
    private String comment;
}
