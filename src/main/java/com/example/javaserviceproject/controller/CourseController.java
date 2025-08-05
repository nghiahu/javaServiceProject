package com.example.javaserviceproject.controller;

import com.example.javaserviceproject.model.dto.request.CourseRequestDTO;
import com.example.javaserviceproject.model.dto.request.CourseUpdateDTO;
import com.example.javaserviceproject.model.dto.request.LessonRequestDTO;
import com.example.javaserviceproject.model.dto.request.ReviewRequestDTO;
import com.example.javaserviceproject.model.dto.response.*;
import com.example.javaserviceproject.model.entity.Courses;
import com.example.javaserviceproject.model.entity.Lessons;
import com.example.javaserviceproject.model.entity.Reviews;
import com.example.javaserviceproject.model.entity.StatusCourse;
import com.example.javaserviceproject.service.impl.CourseServiceImpl;
import com.example.javaserviceproject.service.impl.ReviewServiceImpl;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/courses")
public class CourseController {

    @Autowired
    private CourseServiceImpl courseService;

    @Autowired
    private ReviewServiceImpl reviewService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<CourseResponse>>> getAllCourses(
            @RequestParam(required = false) StatusCourse status,
            @RequestParam(required = false) String search,
            @RequestParam(name = "teacher_id", required = false) Integer teacherId
    ) {
        List<CourseResponse> courses = courseService.filterCourses(status, search, teacherId);
        return new ResponseEntity<>(new ApiResponse<>(true, "filtered-courses", courses, null, LocalDateTime.now()),
                HttpStatus.OK
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CourseInfoResponse>> getCourseById(@PathVariable Integer id) {
        return new ResponseEntity<>(new ApiResponse<>(true, "info-course", courseService.findInfoCourses(id), null, LocalDateTime.now()), HttpStatus.OK);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Courses>> createCourse(@Valid @RequestBody CourseRequestDTO request) {
        Courses created = courseService.createCourse(request);
        return new ResponseEntity<>(new ApiResponse<>(true, "Course created successfully", created, null, LocalDateTime.now()), HttpStatus.CREATED);
    }

    @PutMapping("/{courseId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Courses>> updateCourse(
            @PathVariable Integer courseId,
            @Valid @RequestBody CourseUpdateDTO request) {

        Courses updated = courseService.updateCourse(courseId, request);
        return new ResponseEntity<>(new ApiResponse<>(true, "info-course", updated, null, LocalDateTime.now()), HttpStatus.OK);
    }

    @PutMapping("/{courseId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Courses>> updateStatus(
            @PathVariable Integer courseId,
            @RequestBody StatusCourse request) {

        Courses updated = courseService.updateStatus(courseId, request);
        return new ResponseEntity<>(new ApiResponse<>(true, "info-status", updated, null, LocalDateTime.now()), HttpStatus.OK);
    }

    @DeleteMapping("/{courseId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteCourse(@PathVariable Integer courseId) {
        courseService.deleteCourse(courseId);
        return new ResponseEntity<>(new ApiResponse<>(true, "info-course", null, null, LocalDateTime.now()), HttpStatus.NO_CONTENT);
    }

    @GetMapping("/{courseId}/lessons")
    public ResponseEntity<ApiResponse<List<LessonResponse   >>> getLessons(@PathVariable Integer courseId) {
        return new ResponseEntity<>(new ApiResponse<>(true, "list-lesson", courseService.listLessonsByCourseId(courseId), null, LocalDateTime.now()), HttpStatus.OK);
    }

    @PostMapping("/{courseId}/lessons")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Lessons>> createLesson(@PathVariable Integer courseId,@Valid @RequestBody LessonRequestDTO lessonRequestDTO) {
        return new ResponseEntity<>(new ApiResponse<>(true, "insert-lesson", courseService.insertLesson(courseId, lessonRequestDTO), null, LocalDateTime.now()), HttpStatus.CREATED);
    }

    @GetMapping("/{courseId}/reviews")
    public ResponseEntity<?> getCourseReviews(@PathVariable Integer courseId) {
        List<ReviewResponseDTO> reviews = reviewService.getReviewsByCourseId(courseId);
        return new ResponseEntity<>(new ApiResponse<>(true, "reviews", reviews, null, LocalDateTime.now()), HttpStatus.OK);
    }

    @PostMapping("/{courseId}/reviews")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<?> submitReview(@PathVariable Integer courseId,
                                          @RequestBody @Valid ReviewRequestDTO reviewRequestDTO) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        Reviews reviews = reviewService.submitReview(courseId, reviewRequestDTO, username);
        return new ResponseEntity<>(new ApiResponse<>(true, "review-submitted", reviews, null, LocalDateTime.now()), HttpStatus.OK);
    }
}