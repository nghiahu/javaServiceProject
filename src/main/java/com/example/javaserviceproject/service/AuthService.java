package com.example.javaserviceproject.service;

import com.example.javaserviceproject.model.dto.request.LoginRequestDTO;
import com.example.javaserviceproject.model.dto.request.RegisterRequestDTO;
import com.example.javaserviceproject.model.dto.response.LoginResponse;
import com.example.javaserviceproject.model.entity.User;

public interface AuthService {
    User register(RegisterRequestDTO request);
    LoginResponse login(LoginRequestDTO request);
}
