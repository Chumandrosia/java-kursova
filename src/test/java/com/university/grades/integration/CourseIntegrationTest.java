package com.university.grades.integration;

import com.university.grades.dto.CreateCourseRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * US-7:  Створення навчального курсу
 * US-8:  Перегляд курсів
 * US-9:  Оновлення даних курсу
 * US-10: Видалення курсу
 * US-11: Архівування курсу
 */
@DisplayName("US-7-11: Управління курсами")
class CourseIntegrationTest extends BaseIntegrationTest {

    // ========== US-7: СТВОРЕННЯ КУРСУ ==========

    @Test
    @DisplayName("✓ Створення курсу з валідними даними → 201 Created")
    void createCourse_ValidData_Returns201() throws Exception {
        CreateCourseRequest request = CreateCourseRequest.builder()
                .courseCode("NEW202")
                .courseName("Новий навчальний курс")
                .credits(4)
                .semester(2)
                .academicYear("2025/2026")
                .build();

        mockMvc.perform(post("/api/courses")
                        .header("Authorization", bearerToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.courseCode").value("NEW202"))
                .andExpect(jsonPath("$.courseName").value("Новий навчальний курс"))
                .andExpect(jsonPath("$.credits").value(4))
                .andExpect(jsonPath("$.semester").value(2))
                .andExpect(jsonPath("$.isActive").value(true))
                .andExpect(jsonPath("$.courseId").isNumber());
    }

    @Test
    @DisplayName("✗ Кількість кредитів перевищує максимум (> 10) → 400 Bad Request")
    void createCourse_CreditsExceedMax_Returns400() throws Exception {
        CreateCourseRequest request = CreateCourseRequest.builder()
                .courseCode("BAD101")
                .courseName("Невалідний курс")
                .credits(11)
                .semester(1)
                .academicYear("2025/2026")
                .build();

        mockMvc.perform(post("/api/courses")
                        .header("Authorization", bearerToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("✗ Кількість кредитів менша за мінімум (< 1) → 400 Bad Request")
    void createCourse_CreditsBelowMin_Returns400() throws Exception {
        CreateCourseRequest request = CreateCourseRequest.builder()
                .courseCode("BAD102")
                .courseName("Нульові кредити")
                .credits(0)
                .semester(1)
                .academicYear("2025/2026")
                .build();

        mockMvc.perform(post("/api/courses")
                        .header("Authorization", bearerToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("✗ Відсутній код курсу → 400 Bad Request")
    void createCourse_BlankCourseCode_Returns400() throws Exception {
        CreateCourseRequest request = CreateCourseRequest.builder()
                .courseCode("")
                .courseName("Курс без коду")
                .credits(3)
                .semester(1)
                .academicYear("2025/2026")
                .build();

        mockMvc.perform(post("/api/courses")
                        .header("Authorization", bearerToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("✗ Невалідний семестр (= 3, допустимо 1 або 2) → 400 Bad Request")
    void createCourse_InvalidSemester_Returns400() throws Exception {
        CreateCourseRequest request = CreateCourseRequest.builder()
                .courseCode("SEM999")
                .courseName("Невалідний семестр")
                .credits(3)
                .semester(3)
                .academicYear("2025/2026")
                .build();

        mockMvc.perform(post("/api/courses")
                        .header("Authorization", bearerToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("✗ Запит без авторизації → 401 Unauthorized")
    void createCourse_NoAuth_Returns401() throws Exception {
        CreateCourseRequest request = CreateCourseRequest.builder()
                .courseCode("UNAUTH1")
                .courseName("Без токену")
                .credits(3)
                .semester(1)
                .academicYear("2025/2026")
                .build();

        mockMvc.perform(post("/api/courses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request)))
                .andExpect(status().isUnauthorized());
    }

    // ========== US-8: ПЕРЕГЛЯД КУРСІВ ==========

    @Test
    @DisplayName("✓ Отримання курсу за ID → 200 OK")
    void getCourse_ExistingId_Returns200() throws Exception {
        mockMvc.perform(get("/api/courses/" + testCourse.getCourseId())
                        .header("Authorization", bearerToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.courseId").value(testCourse.getCourseId()))
                .andExpect(jsonPath("$.courseCode").value("TST101"))
                .andExpect(jsonPath("$.isActive").value(true));
    }

    @Test
    @DisplayName("✗ Курс не знайдений → 404 Not Found")
    void getCourse_NonexistentId_Returns404() throws Exception {
        mockMvc.perform(get("/api/courses/99999")
                        .header("Authorization", bearerToken()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value(containsString("Курс")));
    }

    @Test
    @DisplayName("✓ Список усіх курсів (активні + архівовані) → 200 OK")
    void getAllCourses_Returns200WithList() throws Exception {
        mockMvc.perform(get("/api/courses")
                        .header("Authorization", bearerToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));
    }

    @Test
    @DisplayName("✓ Список активних курсів → 200 OK, лише isActive=true")
    void getActiveCourses_Returns200WithActiveOnly() throws Exception {
        mockMvc.perform(get("/api/courses/active")
                        .header("Authorization", bearerToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$[0].isActive").value(true));
    }

    @Test
    @DisplayName("✗ Отримання курсу без авторизації → 401 Unauthorized")
    void getCourse_NoAuth_Returns401() throws Exception {
        mockMvc.perform(get("/api/courses/" + testCourse.getCourseId()))
                .andExpect(status().isUnauthorized());
    }

    // ========== US-9: ОНОВЛЕННЯ КУРСУ ==========

    @Test
    @DisplayName("✓ Оновлення курсу з валідними даними → 200 OK")
    void updateCourse_ValidData_Returns200() throws Exception {
        CreateCourseRequest updateRequest = CreateCourseRequest.builder()
                .courseCode("TST101")
                .courseName("Оновлений тестовий курс")
                .credits(6)
                .semester(2)
                .academicYear("2025/2026")
                .build();

        mockMvc.perform(put("/api/courses/" + testCourse.getCourseId())
                        .header("Authorization", bearerToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.courseName").value("Оновлений тестовий курс"))
                .andExpect(jsonPath("$.credits").value(6))
                .andExpect(jsonPath("$.semester").value(2))
                .andExpect(jsonPath("$.academicYear").value("2025/2026"));
    }

    @Test
    @DisplayName("✗ Оновлення неіснуючого курсу → 404 Not Found")
    void updateCourse_NonexistentId_Returns404() throws Exception {
        CreateCourseRequest updateRequest = CreateCourseRequest.builder()
                .courseCode("GHOST1")
                .courseName("Курс-привид")
                .credits(3)
                .semester(1)
                .academicYear("2025/2026")
                .build();

        mockMvc.perform(put("/api/courses/99999")
                        .header("Authorization", bearerToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(updateRequest)))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("✗ Оновлення з невалідними даними (відсутня назва) → 400 Bad Request")
    void updateCourse_BlankCourseName_Returns400() throws Exception {
        CreateCourseRequest updateRequest = CreateCourseRequest.builder()
                .courseCode("TST101")
                .courseName("")
                .credits(3)
                .semester(1)
                .academicYear("2025/2026")
                .build();

        mockMvc.perform(put("/api/courses/" + testCourse.getCourseId())
                        .header("Authorization", bearerToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(updateRequest)))
                .andExpect(status().isBadRequest());
    }

    // ========== US-10: ВИДАЛЕННЯ КУРСУ ==========

    @Test
    @DisplayName("✓ Видалення існуючого курсу → 204 No Content")
    void deleteCourse_ExistingId_Returns204() throws Exception {
        mockMvc.perform(delete("/api/courses/" + testCourse.getCourseId())
                        .header("Authorization", bearerToken()))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("✗ Видалення неіснуючого курсу → 404 Not Found")
    void deleteCourse_NonexistentId_Returns404() throws Exception {
        mockMvc.perform(delete("/api/courses/99999")
                        .header("Authorization", bearerToken()))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("✗ Видалення курсу без авторизації → 401 Unauthorized")
    void deleteCourse_NoAuth_Returns401() throws Exception {
        mockMvc.perform(delete("/api/courses/" + testCourse.getCourseId()))
                .andExpect(status().isUnauthorized());
    }

    // ========== US-11: АРХІВУВАННЯ КУРСУ ==========

    @Test
    @DisplayName("✓ Архівування існуючого курсу → 200 OK, isActive стає false")
    void archiveCourse_ExistingId_Returns200AndDeactivates() throws Exception {
        mockMvc.perform(post("/api/courses/" + testCourse.getCourseId() + "/archive")
                        .header("Authorization", bearerToken()))
                .andExpect(status().isOk());

        // Перевіряємо, що курс дійсно став неактивним
        mockMvc.perform(get("/api/courses/" + testCourse.getCourseId())
                        .header("Authorization", bearerToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isActive").value(false));
    }

    @Test
    @DisplayName("✗ Архівування неіснуючого курсу → 404 Not Found")
    void archiveCourse_NonexistentId_Returns404() throws Exception {
        mockMvc.perform(post("/api/courses/99999/archive")
                        .header("Authorization", bearerToken()))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("✗ Архівування без авторизації → 401 Unauthorized")
    void archiveCourse_NoAuth_Returns401() throws Exception {
        mockMvc.perform(post("/api/courses/" + testCourse.getCourseId() + "/archive"))
                .andExpect(status().isUnauthorized());
    }
}
