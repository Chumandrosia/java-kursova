package com.university.grades.integration;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * US-1: Автентифікація викладача
 * Як викладач, я хочу входити до системи за email та паролем і отримувати JWT токен
 * для доступу до захищених ресурсів.
 */
@DisplayName("US-1: Автентифікація викладача")
class AuthIntegrationTest extends BaseIntegrationTest {

    // ========== ПОЗИТИВНІ СЦЕНАРІЇ ==========

    @Test
    @DisplayName("✓ Вхід з правильними credentials → 200 + JWT токен")
    void login_ValidCredentials_Returns200WithToken() throws Exception {
        Map<String, String> body = Map.of(
                "email", "test.teacher@test.edu",
                "password", "testpass123");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(body)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.email").value("test.teacher@test.edu"))
                .andExpect(jsonPath("$.expiresIn").value(86400));
    }

    // ========== НЕГАТИВНІ СЦЕНАРІЇ ==========

    @Test
    @DisplayName("✗ Хибний пароль → 401 Unauthorized")
    void login_WrongPassword_Returns401() throws Exception {
        Map<String, String> body = Map.of(
                "email", "test.teacher@test.edu",
                "password", "wrongpassword");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(body)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("✗ Неіснуючий email → 401 Unauthorized")
    void login_NonexistentEmail_Returns401() throws Exception {
        Map<String, String> body = Map.of(
                "email", "nobody@test.edu",
                "password", "testpass123");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(body)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("✗ Порожній email → 400 Bad Request (Bean Validation)")
    void login_BlankEmail_Returns400() throws Exception {
        Map<String, String> body = Map.of(
                "email", "",
                "password", "testpass123");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(body)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("✗ Порожній пароль → 400 Bad Request (Bean Validation)")
    void login_BlankPassword_Returns400() throws Exception {
        Map<String, String> body = Map.of(
                "email", "test.teacher@test.edu",
                "password", "");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(body)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("✗ Невалідний формат email → 400 Bad Request (Bean Validation)")
    void login_InvalidEmailFormat_Returns400() throws Exception {
        Map<String, String> body = Map.of(
                "email", "not-an-email",
                "password", "testpass123");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(body)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("✗ Відсутнє тіло запиту → 500 (GlobalExceptionHandler перехоплює HttpMessageNotReadableException)")
    void login_MissingBody_Returns500() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError());
    }
}
