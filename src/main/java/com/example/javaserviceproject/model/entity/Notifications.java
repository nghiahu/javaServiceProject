package com.example.javaserviceproject.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Notifications {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer notification_id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;
    @Column(nullable = false, columnDefinition = "text")
    private String message;
    @Column(length = 50)
    private String type;
    @Column(length = 500)
    private String target_url;
    @Column(name = "is_read", nullable = false)
    private Boolean is_read = false;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updated_at;

    @PrePersist
    @PreUpdate
    protected void onUpdate() {
        updated_at = LocalDateTime.now();
    }
}
