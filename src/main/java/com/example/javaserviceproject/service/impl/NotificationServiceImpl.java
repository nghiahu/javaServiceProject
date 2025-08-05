package com.example.javaserviceproject.service.impl;

import com.example.javaserviceproject.model.dto.request.NotificationRequestDTO;
import com.example.javaserviceproject.model.dto.response.NotificationResponse;
import com.example.javaserviceproject.model.entity.Notifications;
import com.example.javaserviceproject.model.entity.User;
import com.example.javaserviceproject.repository.NotificationRepository;
import com.example.javaserviceproject.repository.UserRepository;
import com.example.javaserviceproject.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@Service
public class NotificationServiceImpl implements NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public List<NotificationResponse> notificationsByUser(User user) {
        return notificationRepository.findNotificationsByUser(user)
                .stream()
                .map(n -> new NotificationResponse(
                        n.getNotification_id(),
                        n.getMessage(),
                        n.getType(),
                        n.getTarget_url(),
                        n.getIs_read(),
                        n.getCreate_at()
                ))
                .collect(Collectors.toList());
    }


    @Override
    public Notifications readNotification(Integer id) {
        Notifications notifications = notificationRepository.findById(id).orElseThrow(() -> new NoSuchElementException("không tìm thấy thông báo"));
        notifications.setIs_read(true);
        return notificationRepository.save(notifications);
    }

    @Override
    public Notifications createNotification(NotificationRequestDTO notificationRequestDTO) {
        Notifications notifications = new Notifications();
        User user = userRepository.findById(notificationRequestDTO.getUser_id()).orElseThrow(() -> new NoSuchElementException("không tìm thấy người dùng"));
        notifications.setUser(user);
        notifications.setMessage(notificationRequestDTO.getMessage());
        notifications.setType(notificationRequestDTO.getType());
        notifications.setTarget_url(notificationRequestDTO.getTarget());
        return notificationRepository.save(notifications);
    }

    @Override
    public void deleteNotification(Integer id) {
        Notifications notifications = notificationRepository.findById(id).orElseThrow(() -> new NoSuchElementException("không tìm thấy thông báo"));
        notificationRepository.delete(notifications);
    }
}
