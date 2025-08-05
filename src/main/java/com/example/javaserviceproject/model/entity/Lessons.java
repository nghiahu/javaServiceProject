package com.example.javaserviceproject.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Lessons {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer lesson_id;
    @ManyToOne
    @JoinColumn(name = "course_id")
    private Courses course;
    @Column(nullable = false)
    private String title;
    @Column(length = 500)
    private String content_url;
    @Column(columnDefinition = "text")
    private String text_content;
    @Column(nullable = false)
    private int order_index;
    @Column(nullable = false)
    private Boolean is_published = false;
    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    @OneToMany(mappedBy = "lesson")
    private List<LessonProgress> progresses;
}
