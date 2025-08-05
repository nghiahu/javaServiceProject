package com.example.javaserviceproject.service;

import com.example.javaserviceproject.model.dto.response.EnrollmentResponse;
import com.example.javaserviceproject.model.entity.Enrollments;
import com.example.javaserviceproject.model.entity.User;

import java.util.List;

public interface EnrollmentService {
    List<EnrollmentResponse> getEnrollmentsForCurrentStudent();
    Enrollments insertEnrollment(Integer course_id);
    Enrollments getEnrollmentDetailsOfStudent(Integer enrollmentId, User currentUser);
}
