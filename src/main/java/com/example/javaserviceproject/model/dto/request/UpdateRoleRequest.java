package com.example.javaserviceproject.model.dto.request;

import com.example.javaserviceproject.model.entity.Role;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateRoleRequest {
    @NotNull
    private Role role;
}