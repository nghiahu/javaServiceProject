package com.example.javaserviceproject.repository;

import com.example.javaserviceproject.model.entity.Enrollments;
import com.example.javaserviceproject.model.entity.LessonProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LessonProgressRepository extends JpaRepository<LessonProgress, Long> {

    @Query("SELECT lp FROM LessonProgress lp WHERE lp.enrollment.enrollment_id = :enrollmentId AND lp.lesson.lesson_id = :lessonId")
    Optional<LessonProgress> findByEnrollmentAndLesson(@Param("enrollmentId") Integer enrollmentId,
                                                       @Param("lessonId") Integer lessonId);
    int countByEnrollment(Enrollments enrollment);
    int countByEnrollmentAndIsCompletedTrue(Enrollments enrollment);
}
