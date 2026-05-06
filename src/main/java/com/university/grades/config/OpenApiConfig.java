package com.university.grades.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        final String securitySchemeName = "bearerAuth";

        return new OpenAPI()
                .info(new Info()
                        .title("Student Grade Management System API")
                        .description("""
                                REST API для управління студентами, курсами та оцінками університету.

                                **Авторизація:**
                                1. Викличте `POST /api/auth/login` з email та паролем викладача
                                2. Скопіюйте `token` з відповіді
                                3. Натисніть кнопку **Authorize** вгорі та вставте токен

                                **Тестові облікові записи:**
                                - `sidorenko@university.edu` / `password123`
                                - `kovalenko@university.edu` / `password123`
                                - `shevchenko@university.edu` / `password123`
                                """)
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Університет — ІТ відділ")
                                .email("admin@university.edu"))
                        .license(new License().name("MIT License")))
                .servers(List.of(
                        new Server().url("http://localhost:8080").description("Локальний сервер розробки")))
                .addSecurityItem(new SecurityRequirement().addList(securitySchemeName))
                .components(new Components()
                        .addSecuritySchemes(securitySchemeName,
                                new SecurityScheme()
                                        .name(securitySchemeName)
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("Введіть JWT токен, отриманий через POST /api/auth/login")));
    }
}
