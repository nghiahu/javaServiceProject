package com.example.javaserviceproject.service.impl;

import com.example.javaserviceproject.model.dto.request.CourseRequestDTO;
import com.example.javaserviceproject.model.dto.request.CourseUpdateDTO;
import com.example.javaserviceproject.model.entity.Courses;
import com.example.javaserviceproject.model.entity.Role;
import com.example.javaserviceproject.model.entity.StatusCourse;
import com.example.javaserviceproject.model.entity.User;
import com.example.javaserviceproject.repository.CourseRepository;
import com.example.javaserviceproject.repository.UserRepository;
import com.example.javaserviceproject.service.CourseService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class CourseServiceImpl implements CourseService {

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public List<Courses> getAllCourses(StatusCourse status) {
        if (status != null) {
            return courseRepository.findByStatus(status);
        }
        return courseRepository.findAll();
    }

    @Override
    public Courses getCourseById(Integer id) {
        return courseRepository.findById(id).orElseThrow(() -> new NoSuchElementException("Course not found"));
    }

    @Override
    public Courses createCourse(CourseRequestDTO request) {
        User teacher = userRepository.findById(request.getTeacherId())
                .orElseThrow(() -> new NoSuchElementException("Teacher not found"));
        if (!teacher.getRole().equals(Role.TEACHER)){
            throw new RuntimeException("User is not teacher");
        }
        Courses course = new Courses();
        course.setTitle(request.getTitle());
        course.setDescription(request.getDescription());
        course.setPrice(request.getPrice());
        course.setDuration_hours(request.getDurationHours());
        course.setUser(teacher);
        course.setStatus(StatusCourse.DRAFT);
        return courseRepository.save(course);
    }

    @Override
    public Courses updateCourse(Integer courseId, CourseUpdateDTO request) {
        Courses course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));

        if (request.getTeacherId() != null) {
            User teacher = userRepository.findById(request.getTeacherId())
                    .orElseThrow(() -> new RuntimeException("Teacher not found"));

            if (!teacher.getRole().equals(Role.TEACHER)){
                throw new RuntimeException("User is not teacher");
            }
            course.setUser(teacher);
        }

        course.setTitle(request.getTitle());
        course.setDescription(request.getDescription());
        course.setPrice(request.getPrice());
        course.setDuration_hours(request.getDurationHours());

        return courseRepository.save(course);
    }

    @Override
    public Courses updateStatus(Integer courseId, StatusCourse status) {
        Courses course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));
        course.setStatus(status);
        return courseRepository.save(course);
    }

    @Override
    public void deleteCourse(Integer courseId) {
        Courses course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));
        courseRepository.delete(course);
    }
}