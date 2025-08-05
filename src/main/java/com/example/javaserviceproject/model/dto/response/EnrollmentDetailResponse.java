package com.example.javaserviceproject.model.dto.response;

import com.example.javaserviceproject.model.entity.Enrollments;
import com.example.javaserviceproject.model.entity.StatusEnrollment;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class EnrollmentDetailResponse {
    private Integer enrollmentId;
    private String courseTitle;
    private LocalDateTime enrollmentDate;
    private LocalDateTime completedDate;
    private Double progressPercentage;
    private StatusEnrollment status;
    private List<LessonProgressDTO> lessonProgress;

    public EnrollmentDetailResponse(Enrollments e) {
        this.enrollmentId = e.getEnrollment_id();
        this.courseTitle = e.getCourse().getTitle();
        this.enrollmentDate = e.getEnrollmentDate();
        this.completedDate = e.getCompleted_date();
        this.progressPercentage = e.getProgress_percentage();
        this.status = e.getStatus();
    }
}
