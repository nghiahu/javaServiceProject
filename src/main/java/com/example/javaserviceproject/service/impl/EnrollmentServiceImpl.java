package com.example.javaserviceproject.service.impl;

import com.example.javaserviceproject.model.dto.response.EnrollmentResponse;
import com.example.javaserviceproject.model.entity.*;
import com.example.javaserviceproject.repository.*;
import com.example.javaserviceproject.service.EnrollmentService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class EnrollmentServiceImpl implements EnrollmentService {

    @Autowired
    private EnrollmentRepository enrollmentRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private CourseRepository courseRepository;
    @Autowired
    private LessonRepository lessonRepository;
    @Autowired
    private LessonProgressRepository lessonProgressRepository;

    public List<EnrollmentResponse> getEnrollmentsForCurrentStudent() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng"));

        return enrollmentRepository.findByUser(user).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public Enrollments insertEnrollment(Integer courseId) {
        Courses course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy khóa học"));

        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng"));
        boolean exists = enrollmentRepository.existsByUserAndCourse(user, course);
        if (exists) {
            throw new RuntimeException("Bạn đã đăng ký khóa học này.");
        }

        Enrollments enrollment = new Enrollments();
        enrollment.setCourse(course);
        enrollment.setUser(user);
        enrollment.setProgress_percentage(0.0);
        enrollment.setStatus(StatusEnrollment.ENROLLED);
        enrollment = enrollmentRepository.save(enrollment);
        System.out.println("Đã tạo đăng ký ID: " + enrollment.getEnrollment_id());
        List<Lessons> lessons = lessonRepository.findByCourse(course);
        List<LessonProgress> progresses = new ArrayList<>();
        for (Lessons lesson : lessons) {
            if (lesson.getIs_published()){
                LessonProgress p = new LessonProgress();
                p.setEnrollment(enrollment);
                p.setLesson(lesson);
                p.setIsCompleted(false);
                p.setLast_accessed_at(LocalDateTime.now());
                progresses.add(p);
            }
        }

        lessonProgressRepository.saveAll(progresses);

        return enrollment;
    }


    @Override
    public Enrollments getEnrollmentDetailsOfStudent(Integer enrollmentId, User currentUser) {
        return enrollmentRepository.findByIdAndUser(enrollmentId, currentUser)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Không tìm thấy thông tin đăng ký hoặc không phải của bạn"));
    }

    private EnrollmentResponse mapToDTO(Enrollments enrollment) {
        return new EnrollmentResponse(
                enrollment.getCourse().getTitle(),
                enrollment.getEnrollmentDate(),
                enrollment.getStatus(),
                enrollment.getCompleted_date(),
                enrollment.getProgress_percentage()
        );
    }
}
