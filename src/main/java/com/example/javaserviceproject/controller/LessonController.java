package com.example.javaserviceproject.controller;

import com.example.javaserviceproject.model.dto.request.LessonRequestDTO;
import com.example.javaserviceproject.model.dto.response.ApiResponse;
import com.example.javaserviceproject.model.dto.response.LessonContentPreviewDTO;
import com.example.javaserviceproject.model.dto.response.LessonInfoResponse;
import com.example.javaserviceproject.model.entity.Lessons;
import com.example.javaserviceproject.service.impl.LessonServiceImpl;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/v1/lessons")
public class LessonController {

    @Autowired
    private LessonServiceImpl lessonService;

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<LessonInfoResponse>> findLessonById(@PathVariable Integer id) {
        return new ResponseEntity<>(new ApiResponse<>(true, "get-info-lesson", lessonService.getLessonInfo(id), null, LocalDateTime.now()), HttpStatus.OK);
    }

    @PutMapping("/{lessonId}")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Lessons>> updateLesson(@PathVariable Integer lessonId,@Valid @RequestBody LessonRequestDTO lessonRequestDTO) {
        return new ResponseEntity<>(new ApiResponse<>(true, "update-lesson", lessonService.updateLessonById(lessonId, lessonRequestDTO), null, LocalDateTime.now()), HttpStatus.OK);
    }

    @PutMapping("/{lessonId}/publish")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Lessons>> updateStatus(@PathVariable Integer lessonId,@RequestBody Boolean status) {
        return new ResponseEntity<>(new ApiResponse<>(true, "update-status-lesson", lessonService.updateStatus(lessonId,status), null, LocalDateTime.now()), HttpStatus.OK);
    }

    @DeleteMapping("/{lessonId}")
    @PreAuthorize("hasRole('TEACHER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Lessons>> deleteLesson(@PathVariable Integer lessonId) {
        lessonService.deleteLessonById(lessonId);
        return new ResponseEntity<>(new ApiResponse<>(true, "delete-lesson", null, null, LocalDateTime.now()), HttpStatus.NO_CONTENT);
    }

    @GetMapping("/{lessonId}/content_preview")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> getLessonPreview(@PathVariable Integer lessonId) {
        LessonContentPreviewDTO preview = lessonService.getContentPreview(lessonId);
        return new ResponseEntity<>(new ApiResponse<>(true, "content-preview", preview, null, LocalDateTime.now()), HttpStatus.OK);
    }
}
