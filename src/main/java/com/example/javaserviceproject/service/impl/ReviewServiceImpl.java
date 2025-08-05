package com.example.javaserviceproject.service.impl;

import com.example.javaserviceproject.model.dto.request.ReviewRequestDTO;
import com.example.javaserviceproject.model.dto.response.ReviewResponseDTO;
import com.example.javaserviceproject.model.entity.Courses;
import com.example.javaserviceproject.model.entity.Reviews;
import com.example.javaserviceproject.model.entity.User;
import com.example.javaserviceproject.repository.CourseRepository;
import com.example.javaserviceproject.repository.EnrollmentRepository;
import com.example.javaserviceproject.repository.ReviewRepository;
import com.example.javaserviceproject.repository.UserRepository;
import com.example.javaserviceproject.service.ReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReviewServiceImpl implements ReviewService {

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Override
    public List<ReviewResponseDTO> getReviewsByCourseId(Integer courseId) {
        List<Reviews> reviews = reviewRepository.findByCourseId(courseId);
        return reviews.stream().map(r -> new ReviewResponseDTO(
                r.getReview_id(),
                r.getRating(),
                r.getComment(),
                r.getUser().getFull_name(),
                r.getCreatedAt()
        )).collect(Collectors.toList());
    }

    @Override
    public Reviews submitReview(Integer courseId, ReviewRequestDTO requestDTO, String username) {
        User student = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng"));

        boolean hasEnrolled = enrollmentRepository.existsEnrollmentByUserAndCourse(student.getUser_id(), courseId);
        if (!hasEnrolled) {
            throw new RuntimeException("Bạn phải đăng ký khóa học này trước khi đánh giá");
        }

        Courses course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy khóa học"));

        Reviews review = new Reviews();
        review.setCourse(course);
        review.setUser(student);
        review.setRating(requestDTO.getRating());
        review.setComment(requestDTO.getComment());
        review.setCreatedAt(LocalDateTime.now());
        review.setUpdatedAt(LocalDateTime.now());

        return reviewRepository.save(review);
    }

    @Override
    public Reviews updateReview(Integer reviewId, ReviewRequestDTO dto, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng"));

        Reviews review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đánh giá"));

        boolean isOwner = review.getUser().getUser_id().equals(user.getUser_id());
        boolean isAdmin = user.getRole().name().equals("ADMIN");

        if (!isOwner && !isAdmin) {
            throw new RuntimeException("Bạn không được phép chỉnh sửa bài đánh giá này");
        }

        review.setRating(dto.getRating());
        review.setComment(dto.getComment());
        review.setUpdatedAt(LocalDateTime.now());

        return reviewRepository.save(review);
    }

    @Override
    public void deleteReview(Integer reviewId, String username) {
        User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng"));

        Reviews review = reviewRepository.findById(reviewId)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy đánh giá"));

        boolean isOwner = review.getUser().getUser_id().equals(user.getUser_id());
        boolean isAdmin = user.getRole().name().equals("ADMIN");

        if (!isOwner && !isAdmin) {
            throw new RuntimeException("Bạn không được phép xóa bài đánh giá này");
        }

        reviewRepository.delete(review);
    }
}
