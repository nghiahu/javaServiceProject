package com.example.javaserviceproject.service;

import com.example.javaserviceproject.model.dto.request.ReviewRequestDTO;
import com.example.javaserviceproject.model.dto.response.ReviewResponseDTO;
import com.example.javaserviceproject.model.entity.Reviews;

import java.util.List;

public interface ReviewService {
    List<ReviewResponseDTO> getReviewsByCourseId(Integer courseId);
    Reviews submitReview(Integer courseId, ReviewRequestDTO requestDTO, String username);
    Reviews updateReview(Integer reviewId, ReviewRequestDTO dto, String username);
    void deleteReview(Integer reviewId, String username);
}
