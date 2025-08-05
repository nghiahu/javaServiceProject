package com.example.javaserviceproject.service.impl;
import com.example.javaserviceproject.model.dto.request.LessonRequestDTO;
import com.example.javaserviceproject.model.dto.response.LessonContentPreviewDTO;
import com.example.javaserviceproject.model.dto.response.LessonInfoResponse;
import com.example.javaserviceproject.model.entity.Enrollments;
import com.example.javaserviceproject.model.entity.LessonProgress;
import com.example.javaserviceproject.model.entity.Lessons;
import com.example.javaserviceproject.model.entity.User;
import com.example.javaserviceproject.repository.EnrollmentRepository;
import com.example.javaserviceproject.repository.LessonRepository;
import com.example.javaserviceproject.service.LessonService;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.stereotype.Service;
import java.util.NoSuchElementException;

@Service
public class LessonServiceImpl implements LessonService {

    @Autowired
    private LessonRepository lessonRepository;

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    @Override
    public Lessons findLessonById(Integer id) {
        return lessonRepository.findById(id).orElseThrow(() -> new NoSuchElementException("Bài học không tìm thấy"));
    }

    @Override
    public Lessons updateLessonById(Integer id, LessonRequestDTO lessonRequestDTO) {
        Lessons lesson = findLessonById(id);
        lesson.setTitle(lessonRequestDTO.getTitle());
        lesson.setContent_url(lessonRequestDTO.getContent_url());
        lesson.setText_content(lessonRequestDTO.getText_content());
        lesson.setOrder_index(lessonRequestDTO.getOrder_index());
        return lessonRepository.save(lesson);
    }

    @Override
    public Lessons updateStatus(Integer id, Boolean status) {
        Lessons lesson = findLessonById(id);
        lesson.setIs_published(status);
        return lessonRepository.save(lesson);
    }

    @Override
    public void deleteLessonById(Integer id) {
        lessonRepository.findById(id).orElseThrow(() -> new NoSuchElementException("Bài học không tìm thấy"));
        lessonRepository.deleteById(id);
    }

    @Override
    public LessonContentPreviewDTO getContentPreview(Integer lessonId) {
        Lessons lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new RuntimeException("Bài học không tìm thấy"));

        String fullText = lesson.getText_content();
        String preview = fullText != null && fullText.length() > 10
                ? fullText.substring(0, 10) + "..."
                : fullText;

        return new LessonContentPreviewDTO(
                lesson.getLesson_id(),
                lesson.getTitle(),
                preview
        );
    }

    @Override
    public LessonInfoResponse getLessonInfo(Integer lessonId) {
        Lessons lesson = findLessonById(lessonId);
        if (lesson.getIs_published()){
            LessonInfoResponse lessonInfoResponse = new LessonInfoResponse();
            lessonInfoResponse.setLesson_id(lesson.getLesson_id());
            lessonInfoResponse.setTitle(lesson.getTitle());
            lessonInfoResponse.setCourse_title(lesson.getCourse().getTitle());
            lessonInfoResponse.setContent_url(lesson.getContent_url());
            lessonInfoResponse.setText_content(lesson.getText_content());
            lessonInfoResponse.setOrder_index(lesson.getOrder_index());
            return lessonInfoResponse;
        }else{
            throw new RuntimeException("Khóa học không hợp lệ");
        }
    }

}
