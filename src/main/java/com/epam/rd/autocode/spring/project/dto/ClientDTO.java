package com.epam.rd.autocode.spring.project.dto;

import jakarta.validation.constraints.*; // Імпорт валидації
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClientDTO {

    @NotBlank(message = "Name is required")
    @Size(min = 3, max = 50, message = "Name must be between 3 and 50 chars")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @Size(min = 4, message = "Password must be at least 4 chars")
    private String password;

    @Min(value = 0, message = "Balance cannot be negative")
    private BigDecimal balance;

    private boolean isBlocked;
}