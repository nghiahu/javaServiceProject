package com.example.javaserviceproject.service.impl;

import com.example.javaserviceproject.model.dto.request.LoginRequestDTO;
import com.example.javaserviceproject.model.dto.request.RegisterRequestDTO;
import com.example.javaserviceproject.model.dto.response.LoginResponse;
import com.example.javaserviceproject.model.dto.response.ProfileResponse;
import com.example.javaserviceproject.model.entity.Role;
import com.example.javaserviceproject.model.entity.Token;
import com.example.javaserviceproject.model.entity.User;
import com.example.javaserviceproject.repository.TokenRepository;
import com.example.javaserviceproject.repository.UserRepository;
import com.example.javaserviceproject.security.jwt.JWTProvider;
import com.example.javaserviceproject.security.principal.CustomUserDetails;
import com.example.javaserviceproject.security.principal.CustomUserDetailsService;
import com.example.javaserviceproject.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.NoSuchElementException;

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

    @Autowired
    private TokenRepository tokenRepository;

    public void register(RegisterRequestDTO request) {
        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new RuntimeException("Username đã tồn tại");
        }
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("Email đã tồn tại");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setFull_name(request.getFullName());
        user.setPassword_hash(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.STUDENT);
        user.setIsActive(true);

        userRepository.save(user);
    }

    public LoginResponse login(LoginRequestDTO request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        if(!userDetails.isEnabled()){
            throw new RuntimeException("Người dùng đã bị chặn");
        }
        String token = jwtProvider.generateToken(userDetails.getUsername(), "ROLE_" + userDetails.getRole());
        User user = userRepository.findByUsername(authentication.getName()).orElseThrow(() -> new NoSuchElementException("Không tìm thấy tên người dùng"));
        Token tokenEntity = new Token();
        tokenEntity.setToken(token);
        tokenEntity.setUser(user);
        tokenEntity.setRevoked(false);
        tokenEntity.setExpired(false);
        tokenRepository.save(tokenEntity);
        return new LoginResponse(token);
    }

    @Override
    public void logout(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new RuntimeException("Invalid Authorization header");
        }

        String token = authHeader.substring(7);
        Token savedToken = tokenRepository.findByToken(token).orElse(null);
        if (savedToken != null) {
            savedToken.setRevoked(true);
            savedToken.setExpired(true);
            tokenRepository.save(savedToken);
        }
    }

    @Override
    public ProfileResponse getProfile() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy ngườ dùng"));
        ProfileResponse profile = new ProfileResponse();
        profile.setUserId(user.getUser_id());
        profile.setUsername(user.getUsername());
        profile.setFullName(user.getFull_name());
        profile.setEmail(user.getEmail());
        profile.setRole(user.getRole());
        profile.setIsActive(user.getIsActive());
        return profile;
    }
}
