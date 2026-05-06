package com.university.grades.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@Schema(description = "Відповідь з JWT токеном після успішної авторизації")
public class AuthResponse {

    @Schema(description = "JWT access token")
    private String token;

    @Schema(description = "Тип токену", example = "Bearer")
    private String tokenType;

    @Schema(description = "Час дії токену в секундах", example = "86400")
    private Long expiresIn;

    @Schema(description = "Email авторизованого користувача")
    private String email;
}
