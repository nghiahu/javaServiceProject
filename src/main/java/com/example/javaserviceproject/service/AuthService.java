package com.example.javaserviceproject.service;

import com.example.javaserviceproject.model.dto.request.LoginRequestDTO;
import com.example.javaserviceproject.model.dto.request.RegisterRequestDTO;
import com.example.javaserviceproject.model.dto.response.LoginResponse;
import com.example.javaserviceproject.model.dto.response.ProfileResponse;
import jakarta.servlet.http.HttpServletRequest;

public interface AuthService {
    void register(RegisterRequestDTO request);
    LoginResponse login(LoginRequestDTO request);
    void logout(HttpServletRequest request);
    ProfileResponse getProfile();
}
