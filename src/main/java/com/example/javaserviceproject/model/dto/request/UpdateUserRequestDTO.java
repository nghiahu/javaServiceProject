package com.example.javaserviceproject.model.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateUserRequestDTO {
    @NotBlank
    private String username;
    @NotBlank
    private String full_name;
    @Email
    private String email;
    private Boolean isActive;
}
