package com.example.javaserviceproject.controller;

import com.example.javaserviceproject.model.dto.request.ChangePasswordRequest;
import com.example.javaserviceproject.model.dto.request.CreateAccountDTO;
import com.example.javaserviceproject.model.dto.request.UpdateRoleRequest;
import com.example.javaserviceproject.model.dto.request.UpdateUserRequestDTO;
import com.example.javaserviceproject.model.dto.response.ApiResponse;
import com.example.javaserviceproject.model.entity.Role;
import com.example.javaserviceproject.model.entity.User;
import com.example.javaserviceproject.service.impl.UserServiceImpl;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    @Autowired
    private UserServiceImpl userService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<User>>> getAllUsers(
            @RequestParam(required = false) Role role,
            @RequestParam(required = false) Boolean isActive
    ) {
        List<User> users = userService.getAllUsers(role, isActive);
        return new ResponseEntity<>(new ApiResponse<>(true, "list-user", users, null, LocalDateTime.now()), HttpStatus.OK);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<User>> getUserById(@PathVariable Integer id) {
        return new ResponseEntity<>(new ApiResponse<>(true, "user: " + id, userService.getUserById(id),null, LocalDateTime.now()), HttpStatus.OK);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<User>> createUser(@Valid @RequestBody CreateAccountDTO request){
        return new ResponseEntity<>(new ApiResponse<>(true, "createUser successful", userService.createUser(request), null, LocalDateTime.now()), HttpStatus.CREATED);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{userId}/role")
    public ResponseEntity<ApiResponse<User>> updateUserRole(@PathVariable Integer userId, @RequestBody UpdateRoleRequest request) {
        return new ResponseEntity<>(new ApiResponse<>(true, "User role updated successfully", userService.updateUserRole(userId, request.getRole()), null, LocalDateTime.now()), HttpStatus.OK);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{userId}/status")
    public ResponseEntity<ApiResponse<User>> changeStatus(@RequestBody Boolean status, @PathVariable Integer userId) {
        return new ResponseEntity<>(new ApiResponse<>(true, "User status updated successfully", userService.changeStatus(userId, status), null, LocalDateTime.now()), HttpStatus.OK);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<User>> deleteUser(@PathVariable Integer id) {
        userService.deleteUser(id);
        return new ResponseEntity<>(new ApiResponse<>(true, "Delete user successfully", null, null, LocalDateTime.now()), HttpStatus.NO_CONTENT);
    }
    @PutMapping("/{user_id}")
    public ResponseEntity<ApiResponse<User>> updateUser(@PathVariable("user_id") Integer userId,
                                                        @Valid @RequestBody UpdateUserRequestDTO dto) {
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        User updatedUser = userService.updateUser(userId, currentUsername, dto);
        return new ResponseEntity<>(new ApiResponse<>(true, "update-user", updatedUser, null, LocalDateTime.now()), HttpStatus.OK);
    }
    @PutMapping("/{userId}/password")
    public ResponseEntity<ApiResponse<String>> changePassword(
            @PathVariable Integer userId,
            @RequestBody ChangePasswordRequest request) {

        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User requester = userService.getByUsername(username);

        userService.changePassword(userId, request, requester);

        return new ResponseEntity<>(new ApiResponse<>(true, "change password successfully", null, null, LocalDateTime.now()), HttpStatus.OK);
    }
}
