package com.example.javaserviceproject.repository;

import com.example.javaserviceproject.model.entity.Notifications;
import com.example.javaserviceproject.model.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notifications, Integer> {
    List<Notifications> findNotificationsByUser(User user);
}
