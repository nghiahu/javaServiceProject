package com.example.javaserviceproject.repository;
import com.example.javaserviceproject.model.entity.Courses;
import com.example.javaserviceproject.model.entity.Lessons;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface LessonRepository extends JpaRepository<Lessons, Integer> {
    List<Lessons> findByCourse(Courses course);
}
