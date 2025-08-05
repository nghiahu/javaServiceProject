package com.example.javaserviceproject.model.dto.response;

import com.example.javaserviceproject.model.entity.Role;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProfileResponse {
    Integer userId;
    String username;
    String fullName;
    String email;
    Role role;
    Boolean isActive;
}
