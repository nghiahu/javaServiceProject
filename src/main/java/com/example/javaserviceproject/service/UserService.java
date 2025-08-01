package com.example.javaserviceproject.service;

import com.example.javaserviceproject.model.dto.request.CreateAccountDTO;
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
}
