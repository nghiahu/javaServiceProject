package com.example.javaserviceproject.controller;

import com.example.javaserviceproject.model.dto.response.ApiResponse;
import com.example.javaserviceproject.model.dto.response.StudentProgressDTO;
import com.example.javaserviceproject.model.dto.response.TeacherCourseOverviewDTO;
import com.example.javaserviceproject.model.dto.response.TopCourseDTO;
import com.example.javaserviceproject.service.CourseService;
import com.example.javaserviceproject.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/reports")
@PreAuthorize("hasRole('ADMIN')")
public class ReportController {

    @Autowired
    private CourseService courseService;

    @Autowired
    private UserService userService;

    @GetMapping("/top_courses")
    public ResponseEntity<ApiResponse<List<TopCourseDTO>>> getTopCourses() {
        List<TopCourseDTO> topCourses = courseService.getTopCourses(3);
        return new ResponseEntity<>(new ApiResponse<>(true, "top-course", topCourses, null, LocalDateTime.now()), HttpStatus.OK);
    }
    @GetMapping("/student_progress/{studentId}")
    public ResponseEntity<ApiResponse<List<StudentProgressDTO>>> getStudentProgress(@PathVariable Integer studentId) {
        List<StudentProgressDTO> progressList = userService.getStudentProgress(studentId);
        return new ResponseEntity<>(new ApiResponse<>(true, "student-progress", progressList, null, LocalDateTime.now()), HttpStatus.OK);
    }

    @GetMapping("/teacher_courses_overview/{teacherId}")
    public ResponseEntity<?> getTeacherCoursesOverview(@PathVariable Integer teacherId) {
        List<TeacherCourseOverviewDTO> overview = courseService.getTeacherCoursesOverview(teacherId);
        return new ResponseEntity<>(new ApiResponse<>(true, "teacher-courses", overview, null, LocalDateTime.now()), HttpStatus.OK);
    }
}
