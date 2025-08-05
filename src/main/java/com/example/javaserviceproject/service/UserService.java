package com.example.javaserviceproject.service;

import com.example.javaserviceproject.model.dto.request.ChangePasswordRequest;
import com.example.javaserviceproject.model.dto.request.CreateAccountDTO;
import com.example.javaserviceproject.model.dto.request.UpdateUserRequestDTO;
import com.example.javaserviceproject.model.dto.response.StudentProgressDTO;
import com.example.javaserviceproject.model.entity.Role;
import com.example.javaserviceproject.model.entity.User;

import java.util.List;

public interface UserService {
    List<User> getAllUsers(Role role, Boolean isActive);
    User getUserById(Integer id);
    User getByUsername(String username);
    User createUser(CreateAccountDTO request);
    User updateUserRole(Integer id, Role role);
    User changeStatus(Integer id, Boolean isActive);
    void deleteUser(Integer id);
    User updateUser(Integer targetUserId, String currentUsername, UpdateUserRequestDTO dto);
    void changePassword(Integer userId, ChangePasswordRequest request, User requester);
    List<StudentProgressDTO> getStudentProgress(Integer studentId);
}
