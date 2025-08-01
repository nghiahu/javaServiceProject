package com.example.javaserviceproject.model.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Data
@Table(
        name = "enrollments",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"student_id", "course_id"})
        }
)
@AllArgsConstructor
@NoArgsConstructor
public class Enrollments {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer enrollment_id;
    @ManyToOne
    @JoinColumn(name = "student_id")
    private User user;
    @ManyToOne
    @JoinColumn(name = "course_id")
    private Courses course;
    @Column(nullable = false)
    private LocalDateTime enrollmentDate;

    @PrePersist
    public void onCreate() {
        enrollmentDate = LocalDateTime.now();
    }
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusEnrollment status = StatusEnrollment.ENROLLED;
    @Column(columnDefinition = "datetime")
    private LocalDateTime completed_date;
    @Column(nullable = false, columnDefinition = "decimal(10,2) default(0.00) check(progress_percentage >= 0 AND progress_percentage <= 100)")
    private Double progress_percentage;

    @OneToMany(mappedBy = "enrollment")
    @JsonIgnore
    private List<LessonProgress> lessonProgress;
}
