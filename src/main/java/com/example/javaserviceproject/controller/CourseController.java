package com.example.javaserviceproject.controller;

import com.example.javaserviceproject.model.dto.request.CourseRequestDTO;
import com.example.javaserviceproject.model.dto.request.CourseUpdateDTO;
import com.example.javaserviceproject.model.dto.response.ApiResponse;
import com.example.javaserviceproject.model.entity.Courses;
import com.example.javaserviceproject.model.entity.StatusCourse;
import com.example.javaserviceproject.service.impl.CourseServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/courses")
public class CourseController {

    @Autowired
    private CourseServiceImpl courseService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<Courses>>> getAllCourses(
            @RequestParam(required = false) StatusCourse status) {
        List<Courses> courses = courseService.getAllCourses(status);
        return new ResponseEntity<>(new ApiResponse<>(true, "all-courses", courseService.getAllCourses(status), null, LocalDateTime.now()), HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Courses>> getCourseById(@PathVariable Integer id) {
        return new ResponseEntity<>(new ApiResponse<>(true, "info-course", courseService.getCourseById(id), null, LocalDateTime.now()), HttpStatus.OK);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Courses>> createCourse(@RequestBody CourseRequestDTO request) {
        Courses created = courseService.createCourse(request);
        return new ResponseEntity<>(new ApiResponse<>(true, "Course created successfully", created, null, LocalDateTime.now()), HttpStatus.CREATED);
    }

    @PutMapping("/{courseId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Courses>> updateCourse(
            @PathVariable Integer courseId,
            @RequestBody CourseUpdateDTO request) {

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
}