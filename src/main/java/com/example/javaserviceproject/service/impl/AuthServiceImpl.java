package com.example.javaserviceproject.service.impl;

import com.example.javaserviceproject.model.dto.request.LoginRequestDTO;
import com.example.javaserviceproject.model.dto.request.RegisterRequestDTO;
import com.example.javaserviceproject.model.dto.response.LoginResponse;
import com.example.javaserviceproject.model.entity.Role;
import com.example.javaserviceproject.model.entity.User;
import com.example.javaserviceproject.repository.UserRepository;
import com.example.javaserviceproject.security.jwt.JWTProvider;
import com.example.javaserviceproject.security.principal.CustomUserDetails;
import com.example.javaserviceproject.security.principal.CustomUserDetailsService;
import com.example.javaserviceproject.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JWTProvider jwtProvider;

    @Autowired
    private CustomUserDetailsService customUserDetailsService;

    public User register(RegisterRequestDTO request) {
        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new RuntimeException("Username already exists");
        }
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("Email already exists");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setFull_name(request.getFullName());
        user.setPassword_hash(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.STUDENT);
        user.setIsActive(true);

        return userRepository.save(user);
    }

    public LoginResponse login(LoginRequestDTO request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        if(!userDetails.isEnabled()){
            throw new RuntimeException("Use has been blocked");
        }
        String token = jwtProvider.generateToken(userDetails.getUsername(), "ROLE_" + userDetails.getRole());
        return new LoginResponse(token);

    }
}
