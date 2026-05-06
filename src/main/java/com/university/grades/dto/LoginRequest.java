package com.university.grades.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "Запит для авторизації")
public class LoginRequest {

    @Email(message = "Невірний формат email")
    @NotBlank(message = "Email обов'язковий")
    @Schema(description = "Email викладача", example = "sidorenko@university.edu")
    private String email;

    @NotBlank(message = "Пароль обов'язковий")
    @Schema(description = "Пароль", example = "password123")
    private String password;
}
