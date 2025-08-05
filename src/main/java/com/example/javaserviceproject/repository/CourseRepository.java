package com.example.javaserviceproject.repository;

import com.example.javaserviceproject.model.entity.Courses;
import com.example.javaserviceproject.model.entity.StatusCourse;
import com.example.javaserviceproject.model.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CourseRepository extends JpaRepository<Courses, Integer> {
    List<Courses> findByStatus(StatusCourse status);
    @Query("SELECT c FROM Courses c WHERE " +
            "LOWER(c.title) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(c.description) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Courses> searchByKeyword(@Param("keyword") String keyword);
    List<Courses> findCoursesByUser(User user);
    @Query("""
        SELECT c FROM Courses c
        LEFT JOIN c.enrollments e
        GROUP BY c
        ORDER BY COUNT(e) DESC
        LIMIT :limit
    """)
    List<Courses> findTopCoursesByEnrollment(int limit);
}
