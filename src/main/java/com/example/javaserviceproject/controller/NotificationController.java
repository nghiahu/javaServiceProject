package com.example.javaserviceproject.controller;

import com.example.javaserviceproject.model.dto.request.NotificationRequestDTO;
import com.example.javaserviceproject.model.dto.response.ApiResponse;
import com.example.javaserviceproject.model.dto.response.NotificationResponse;
import com.example.javaserviceproject.model.entity.Notifications;
import com.example.javaserviceproject.model.entity.User;
import com.example.javaserviceproject.service.NotificationService;
import com.example.javaserviceproject.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.repository.query.Param;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;
    @Autowired
    private UserService userService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<NotificationResponse>>> getAllNotificationsByUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userService.getByUsername(username);
        return new ResponseEntity<>(new ApiResponse<>(true, "get-all-notifications", notificationService.notificationsByUser(user),null, LocalDateTime.now()), HttpStatus.OK);
    }

    @PutMapping("/{notification_id}/read")
    public ResponseEntity<ApiResponse<Notifications>> readNotification(@PathVariable Integer notification_id ) {
        return new ResponseEntity<>(new ApiResponse<>(true, "read-notification", notificationService.readNotification(notification_id), null, LocalDateTime.now()), HttpStatus.OK);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<ApiResponse<Notifications>> createNotification(@RequestBody NotificationRequestDTO notificationRequestDTO) {
        return new ResponseEntity<>(new ApiResponse<>(true, "create-notification", notificationService.createNotification(notificationRequestDTO), null, LocalDateTime.now()), HttpStatus.OK);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{notification_id}")
    public ResponseEntity<ApiResponse<String>> deleteNotification(@PathVariable Integer notification_id) {
        notificationService.deleteNotification(notification_id);
        return new ResponseEntity<>(new ApiResponse<>(true, "delete-notification", "Deleted notification success", null, LocalDateTime.now()), HttpStatus.NO_CONTENT);
    }
}
