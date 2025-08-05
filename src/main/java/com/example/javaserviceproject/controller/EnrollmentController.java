package com.example.javaserviceproject.controller;

import com.example.javaserviceproject.model.dto.request.UpdateUserRequestDTO;
import com.example.javaserviceproject.model.dto.response.ApiResponse;
import com.example.javaserviceproject.model.dto.response.EnrollmentDetailResponse;
import com.example.javaserviceproject.model.dto.response.EnrollmentResponse;
import com.example.javaserviceproject.model.entity.Enrollments;
import com.example.javaserviceproject.model.entity.User;
import com.example.javaserviceproject.service.EnrollmentService;
import com.example.javaserviceproject.service.LessonProgressService;
import com.example.javaserviceproject.service.LessonService;
import com.example.javaserviceproject.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/enrollments")
public class EnrollmentController {

    @Autowired
    private EnrollmentService enrollmentService;

    @Autowired
    private UserService userService;

    @Autowired
    private LessonProgressService lessonProgressService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<EnrollmentResponse>>> getEnrollmentsForCurrentStudent() {
        List<EnrollmentResponse> result = enrollmentService.getEnrollmentsForCurrentStudent();
        return new ResponseEntity<>(new ApiResponse<>(true, "list-enrollment-student", result, null, LocalDateTime.now()), HttpStatus.OK);
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Enrollments>> registerCourse(@RequestBody Integer courseId){
        return new ResponseEntity<>(new ApiResponse<>(true, "register-course", enrollmentService.insertEnrollment(courseId), null, LocalDateTime.now()), HttpStatus.CREATED);
    }

    @GetMapping("/{enrollmentId}")
    public ResponseEntity<ApiResponse<EnrollmentDetailResponse>> getEnrollmentDetails(
            @PathVariable Integer enrollmentId,
            Authentication authentication) {
        String username = authentication.getName();
        User user = userService.getByUsername(username);
        Enrollments enrollment = enrollmentService.getEnrollmentDetailsOfStudent(enrollmentId, user);
        EnrollmentDetailResponse dto = new EnrollmentDetailResponse(enrollment);
        return new ResponseEntity<>(
                new ApiResponse<>(true, "detail-enrollment", dto, null, LocalDateTime.now()),
                HttpStatus.OK
        );
    }

    @PutMapping("/{enrollmentId}/complete_lesson/{lessonId}")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ApiResponse<String>> completeLesson(
            @PathVariable Integer enrollmentId,
            @PathVariable Integer lessonId,
            Authentication authentication) {

        String username = authentication.getName();
        User user = userService.getByUsername(username);

        lessonProgressService.markLessonAsCompleted(enrollmentId, lessonId, user);

        return new ResponseEntity<>(new ApiResponse<>(true, "Lesson marked as completed", "SUCCESS", null, LocalDateTime.now()), HttpStatus.OK);
    }

}
