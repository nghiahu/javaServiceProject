package com.example.javaserviceproject.service;

import com.example.javaserviceproject.model.entity.User;

public interface LessonProgressService {
    void markLessonAsCompleted(Integer enrollmentId, Integer lessonId, User currentUser);
}
