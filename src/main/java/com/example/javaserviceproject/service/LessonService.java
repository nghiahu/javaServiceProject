package com.example.javaserviceproject.service;

import com.example.javaserviceproject.model.dto.request.LessonRequestDTO;
import com.example.javaserviceproject.model.dto.response.LessonContentPreviewDTO;
import com.example.javaserviceproject.model.dto.response.LessonInfoResponse;
import com.example.javaserviceproject.model.entity.Lessons;

public interface LessonService {
    Lessons findLessonById(Integer id);
    Lessons updateLessonById(Integer id, LessonRequestDTO lessonRequestDTO);
    Lessons updateStatus(Integer id, Boolean status);
    void deleteLessonById(Integer id);
    LessonContentPreviewDTO getContentPreview(Integer lessonId);
    LessonInfoResponse getLessonInfo(Integer lessonId);
}
