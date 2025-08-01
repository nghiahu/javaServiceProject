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
@AllArgsConstructor
@NoArgsConstructor
public class Courses {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(nullable = false)
    private String title;
    @Column(columnDefinition = "text")
    private String description;
    @ManyToOne
    @JoinColumn(name = "teacher_id")
    private User user;
    @Column(nullable = false, columnDefinition = "decimal(10,2)")
    private Double price = 0.00;
    private int duration_hours;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusCourse status = StatusCourse.DRAFT;
    @Column(nullable = false)
    private LocalDateTime created_at;

    @Column(nullable = false)
    private LocalDateTime updated_at;

    @PrePersist
    protected void onCreate() {
        created_at = updated_at = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updated_at = LocalDateTime.now();
    }

    @OneToMany(mappedBy = "course")
    @JsonIgnore
    private List<Lessons> lessons;

    @OneToMany(mappedBy = "course")
    @JsonIgnore
    private List<Enrollments> enrollments;

    @OneToMany(mappedBy = "course")
    @JsonIgnore
    private List<Reviews> reviews;
}
