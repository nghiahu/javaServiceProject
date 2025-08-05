package com.example.javaserviceproject.service.impl;

import com.example.javaserviceproject.model.entity.Enrollments;
import com.example.javaserviceproject.model.entity.LessonProgress;
import com.example.javaserviceproject.model.entity.User;
import com.example.javaserviceproject.repository.EnrollmentRepository;
import com.example.javaserviceproject.repository.LessonProgressRepository;
import com.example.javaserviceproject.service.LessonProgressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

@Service
public class LessonProgressServiceImpl implements LessonProgressService {

    @Autowired
    private LessonProgressRepository lessonProgressRepository;
    @Autowired
    private EnrollmentRepository enrollmentRepository;

    @Override
    public void markLessonAsCompleted(Integer enrollmentId, Integer lessonId, User currentUser) {
        Enrollments enrollment = enrollmentRepository.findByIdAndUser(enrollmentId, currentUser)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "Không tìm thấy thông tin đăng ký hoặc không phải của bạn"));

        LessonProgress progress = lessonProgressRepository.findByEnrollmentAndLesson(enrollmentId, lessonId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy tiến độ bài học"));

        if (!progress.getIsCompleted()) {
            progress.setIsCompleted(true);
            progress.setCompleted_at(LocalDateTime.now());
            lessonProgressRepository.save(progress);
        }
        updateProgressPercentage(enrollment);
    }
    public void updateProgressPercentage(Enrollments enrollment) {
        long totalLessons = lessonProgressRepository.countByEnrollment(enrollment);
        long completedLessons = lessonProgressRepository.countByEnrollmentAndIsCompletedTrue(enrollment);
        double percentage = (completedLessons * 100.0) / totalLessons;
        enrollment.setProgress_percentage(percentage);
        enrollmentRepository.save(enrollment);
    }

}
