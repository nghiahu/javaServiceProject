package com.example.javaserviceproject.service.impl;

import com.example.javaserviceproject.model.dto.request.CreateAccountDTO;
import com.example.javaserviceproject.model.entity.Role;
import com.example.javaserviceproject.model.entity.User;
import com.example.javaserviceproject.repository.UserRepository;
import com.example.javaserviceproject.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public List<User> getAllUsers(Role role, Boolean isActive) {
        if (role != null && isActive != null) {
            return userRepository.findByRoleAndIsActive(role, isActive);
        } else if (role != null) {
            return userRepository.findByRole(role);
        } else if (isActive != null) {
            return userRepository.findByIsActive(isActive);
        } else {
            return userRepository.findAll();
        }
    }

    @Override
    public User getUserById(Integer id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("User not found with id " + id));
    }

    @Override
    public User getByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
    }

    @Override
    public User createUser(CreateAccountDTO request) {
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
        user.setRole(request.getRole());
        user.setIsActive(true);

        return userRepository.save(user);
    }

    @Override
    public User updateUserRole(Integer id, Role role) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getRole().equals(Role.ADMIN)) {
            throw new RuntimeException("Cannot change role of an ADMIN user");
        }

        user.setRole(role);
        return userRepository.save(user);
    }

    @Override
    public User changeStatus(Integer id, Boolean isActive) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        if (user.getRole().equals(Role.ADMIN)) {
            throw new RuntimeException("Cannot change status of an ADMIN user");
        }
        user.setIsActive(isActive);
        return userRepository.save(user);
    }

    @Override
    public void deleteUser(Integer id) {
        User user = userRepository.findById(id).orElseThrow(() -> new RuntimeException("User not found"));
        if (user.getRole().equals(Role.ADMIN)) {
            throw new RuntimeException("Cannot delete an ADMIN user");
        }
        userRepository.deleteById(id);
    }

}
