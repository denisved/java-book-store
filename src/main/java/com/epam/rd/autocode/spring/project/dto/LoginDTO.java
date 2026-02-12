package com.epam.rd.autocode.spring.project.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginDTO {
    @NotBlank(message = "Email cannot be empty")
    private String username;

    @NotBlank(message = "Password cannot be empty")
    private String password;
}