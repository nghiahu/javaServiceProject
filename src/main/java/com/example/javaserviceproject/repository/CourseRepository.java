package com.example.javaserviceproject.repository;

import com.example.javaserviceproject.model.entity.Courses;
import com.example.javaserviceproject.model.entity.StatusCourse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CourseRepository extends JpaRepository<Courses, Integer> {
    List<Courses> findByStatus(StatusCourse status);
}
