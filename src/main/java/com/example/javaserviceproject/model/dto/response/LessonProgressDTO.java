package com.example.javaserviceproject.model.dto.response;

import com.example.javaserviceproject.model.entity.LessonProgress;
import lombok.Data;

@Data
public class LessonProgressDTO {
    private Integer lessonId;
    private String lessonTitle;
    private Boolean isCompleted;

    public LessonProgressDTO(LessonProgress lp) {
        this.lessonId = lp.getLesson().getLesson_id();
        this.lessonTitle = lp.getLesson().getTitle();
        this.isCompleted = lp.getIsCompleted();
    }
}
