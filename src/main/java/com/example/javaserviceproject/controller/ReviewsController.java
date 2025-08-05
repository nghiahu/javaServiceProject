package com.example.javaserviceproject.controller;

import com.example.javaserviceproject.model.dto.request.ReviewRequestDTO;
import com.example.javaserviceproject.model.dto.response.ApiResponse;
import com.example.javaserviceproject.model.entity.Reviews;
import com.example.javaserviceproject.service.impl.ReviewServiceImpl;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/v1/reviews")
public class ReviewsController {

    @Autowired
    private ReviewServiceImpl reviewServiceImpl;

    @PutMapping("/{reviewId}")
    @PreAuthorize("hasRole('STUDENT') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Reviews>> updateReview(@PathVariable Integer reviewId,
                                                             @RequestBody @Valid ReviewRequestDTO dto) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return new ResponseEntity<>(new ApiResponse<>(true, "update-revive", reviewServiceImpl.updateReview(reviewId, dto, username), null, LocalDateTime.now()), HttpStatus.OK);
    }
    @DeleteMapping("/{reviewId}")
    @PreAuthorize("hasRole('STUDENT') or hasRole('ADMIN')")
    public ResponseEntity<?> deleteReview(@PathVariable Integer reviewId) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        reviewServiceImpl.deleteReview(reviewId, username);
        return new ResponseEntity<>(new ApiResponse<>(true, "Delete-review", "Deleted successfully",null, LocalDateTime.now()), HttpStatus.OK);
    }
}
