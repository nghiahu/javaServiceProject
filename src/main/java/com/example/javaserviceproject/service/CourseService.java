package com.example.javaserviceproject.service;

import com.example.javaserviceproject.model.dto.request.CourseRequestDTO;
import com.example.javaserviceproject.model.dto.request.CourseUpdateDTO;
import com.example.javaserviceproject.model.entity.Courses;
import com.example.javaserviceproject.model.entity.StatusCourse;

import java.util.List;

public interface CourseService {
    List<Courses> getAllCourses(StatusCourse status);
    Courses getCourseById(Integer id);
    Courses createCourse(CourseRequestDTO request);
    Courses updateCourse(Integer courseId, CourseUpdateDTO request);
    Courses updateStatus(Integer courseId, StatusCourse status);
    void deleteCourse(Integer courseId);
}
