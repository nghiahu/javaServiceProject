package com.example.javaserviceproject.repository;

import com.example.javaserviceproject.model.entity.Courses;
import com.example.javaserviceproject.model.entity.Enrollments;
import com.example.javaserviceproject.model.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EnrollmentRepository extends JpaRepository<Enrollments, Integer> {
    List<Enrollments> findByUser(User user);
    @Query("SELECT e FROM Enrollments e WHERE e.enrollment_id = :enrollmentId AND e.user = :user")
    Optional<Enrollments> findByIdAndUser(@Param("enrollmentId") Integer enrollmentId,
                                         @Param("user") User user);
    boolean existsByUserAndCourse(User user, Courses course);

    @Query("""
    SELECT COUNT(e) > 0
    FROM Enrollments e
    WHERE e.user.user_id = :userId AND e.course.id = :courseId
""")
    boolean existsEnrollmentByUserAndCourse(Integer userId, Integer courseId);

}
