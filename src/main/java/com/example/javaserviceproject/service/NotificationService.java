package com.example.javaserviceproject.service;

import com.example.javaserviceproject.model.dto.request.NotificationRequestDTO;
import com.example.javaserviceproject.model.dto.response.NotificationResponse;
import com.example.javaserviceproject.model.entity.Notifications;
import com.example.javaserviceproject.model.entity.User;

import java.util.List;

public interface NotificationService {
    List<NotificationResponse> notificationsByUser(User user);
    Notifications readNotification(Integer id);
    Notifications createNotification(NotificationRequestDTO notificationRequestDTO);
    void deleteNotification(Integer id);
}
