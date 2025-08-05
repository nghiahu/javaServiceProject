package com.example.javaserviceproject.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Data
@Table(
        name = "lesson_progress",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"enrollment_id", "lesson_id"})
        }
)
@NoArgsConstructor
@AllArgsConstructor
    public class LessonProgress {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer progress_id;
    @ManyToOne
    @JoinColumn(name = "enrollment_id")
    private Enrollments enrollment;
    @ManyToOne
    @JoinColumn(name = "lesson_id")
    private Lessons lesson;
    @Column(name = "is_completed")
    private Boolean isCompleted = false;
    @Column(columnDefinition = "datetime")
    private LocalDateTime completed_at;
    @Column(nullable = false)
    private LocalDateTime last_accessed_at;

    @PrePersist
    protected void onCreate() {
        last_accessed_at = LocalDateTime.now();
    }
}
