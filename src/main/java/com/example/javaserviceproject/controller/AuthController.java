package com.example.javaserviceproject.controller;

import com.example.javaserviceproject.model.dto.request.LoginRequestDTO;
import com.example.javaserviceproject.model.dto.request.RegisterRequestDTO;
import com.example.javaserviceproject.model.dto.response.ApiResponse;
import com.example.javaserviceproject.model.dto.response.LoginResponse;
import com.example.javaserviceproject.model.dto.response.ProfileResponse;
import com.example.javaserviceproject.model.entity.User;
import com.example.javaserviceproject.repository.UserRepository;
import com.example.javaserviceproject.security.jwt.JWTProvider;
import com.example.javaserviceproject.service.AuthService;
import com.example.javaserviceproject.service.impl.UserServiceImpl;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @Autowired
    private JWTProvider jwtProvider;

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<?>> register(@Valid @RequestBody RegisterRequestDTO request) {
        authService.register(request);
        return new ResponseEntity<>(new ApiResponse<>(true, "Registration successful", null, null, LocalDateTime.now()), HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequestDTO request) {
        return new ResponseEntity<>(new ApiResponse<>(true, "login successful", authService.login(request), null, LocalDateTime.now()), HttpStatus.OK);
    }

    @PostMapping("/verify")
    public ResponseEntity<?> verifyToken(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Missing or invalid Authorization header");
        }
        String token = authHeader.substring(7);
        if (!jwtProvider.validateToken(token)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid or expired token");
        }
        String username = jwtProvider.getUsernameFromToken(token);
        return ResponseEntity.ok(Map.of("username", username, "valid", true));
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<ProfileResponse>> getCurrentUser() {
        return new ResponseEntity<>(new ApiResponse<>(true, "profile_user", authService.getProfile(), null, LocalDateTime.now()), HttpStatus.OK);
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<String>> logout(HttpServletRequest request) {
        authService.logout(request);
        return new ResponseEntity<>(new ApiResponse<>(true, "Logout", "Logout successful", null, LocalDateTime.now()), HttpStatus.OK);
    }
}