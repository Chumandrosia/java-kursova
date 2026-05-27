package com.university.grades.integration;

import com.university.grades.dto.CreateStudentRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.time.LocalDate;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * US-2: Реєстрація студента
 * US-3: Перегляд інформації про студентів
 * US-4: Оновлення даних студента
 * US-5: Видалення студента
 * US-6: Розрахунок GPA студента
 */
@DisplayName("US-2-6: Управління студентами")
class StudentIntegrationTest extends BaseIntegrationTest {

    // ========== US-2: РЕЄСТРАЦІЯ СТУДЕНТА ==========

    @Test
    @DisplayName("✓ Створення студента з валідними даними → 201 Created")
    void createStudent_ValidData_Returns201() throws Exception {
        CreateStudentRequest request = CreateStudentRequest.builder()
                .firstName("Новий")
                .lastName("Студент")
                .email("new.student@test.edu")
                .dateOfBirth(LocalDate.of(2001, 3, 10))
                .enrollmentYear(2021)
                .groupId(testGroup.getGroupId())
                .password("newpass123")
                .build();

        mockMvc.perform(post("/api/students")
                        .header("Authorization", bearerToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("new.student@test.edu"))
                .andExpect(jsonPath("$.firstName").value("Новий"))
                .andExpect(jsonPath("$.lastName").value("Студент"))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.studentId").isNumber())
                .andExpect(jsonPath("$.groupName").value("ТТ-01"));
    }

    @Test
    @DisplayName("✗ Дублікат email → 400 Bad Request")
    void createStudent_DuplicateEmail_Returns400() throws Exception {
        CreateStudentRequest request = CreateStudentRequest.builder()
                .firstName("Дублікат")
                .lastName("Студент")
                .email("test.student@test.edu") // вже існує в @BeforeEach
                .dateOfBirth(LocalDate.of(2001, 3, 10))
                .enrollmentYear(2021)
                .groupId(testGroup.getGroupId())
                .password("pass123456")
                .build();

        mockMvc.perform(post("/api/students")
                        .header("Authorization", bearerToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("Email")));
    }

    @Test
    @DisplayName("✗ Неіснуюча група → 404 Not Found")
    void createStudent_InvalidGroupId_Returns404() throws Exception {
        CreateStudentRequest request = CreateStudentRequest.builder()
                .firstName("Новий")
                .lastName("Студент")
                .email("another.student@test.edu")
                .dateOfBirth(LocalDate.of(2001, 3, 10))
                .enrollmentYear(2021)
                .groupId(99999L)
                .password("pass123456")
                .build();

        mockMvc.perform(post("/api/students")
                        .header("Authorization", bearerToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("✗ Порожнє ім'я → 400 Bad Request (Bean Validation)")
    void createStudent_BlankFirstName_Returns400() throws Exception {
        CreateStudentRequest request = CreateStudentRequest.builder()
                .firstName("")
                .lastName("Студент")
                .email("noname.student@test.edu")
                .dateOfBirth(LocalDate.of(2001, 3, 10))
                .enrollmentYear(2021)
                .groupId(testGroup.getGroupId())
                .password("pass123456")
                .build();

        mockMvc.perform(post("/api/students")
                        .header("Authorization", bearerToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("✗ Короткий пароль (< 6 символів) → 400 Bad Request")
    void createStudent_ShortPassword_Returns400() throws Exception {
        CreateStudentRequest request = CreateStudentRequest.builder()
                .firstName("Тест")
                .lastName("Студент")
                .email("short.pass@test.edu")
                .dateOfBirth(LocalDate.of(2001, 3, 10))
                .enrollmentYear(2021)
                .groupId(testGroup.getGroupId())
                .password("abc")
                .build();

        mockMvc.perform(post("/api/students")
                        .header("Authorization", bearerToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("✗ Відсутній токен авторизації → 401 Unauthorized")
    void createStudent_NoAuth_Returns401() throws Exception {
        CreateStudentRequest request = CreateStudentRequest.builder()
                .firstName("Новий")
                .lastName("Студент")
                .email("noauth.student@test.edu")
                .dateOfBirth(LocalDate.of(2001, 3, 10))
                .enrollmentYear(2021)
                .groupId(testGroup.getGroupId())
                .password("pass123456")
                .build();

        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request)))
                .andExpect(status().isUnauthorized());
    }

    // ========== US-3: ПЕРЕГЛЯД СТУДЕНТІВ ==========

    @Test
    @DisplayName("✓ Отримання студента за ID → 200 OK")
    void getStudent_ExistingId_Returns200() throws Exception {
        mockMvc.perform(get("/api/students/" + testStudent.getStudentId())
                        .header("Authorization", bearerToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentId").value(testStudent.getStudentId()))
                .andExpect(jsonPath("$.email").value("test.student@test.edu"))
                .andExpect(jsonPath("$.firstName").value("Тест"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    @DisplayName("✗ Студент не знайдений → 404 Not Found")
    void getStudent_NonexistentId_Returns404() throws Exception {
        mockMvc.perform(get("/api/students/99999")
                        .header("Authorization", bearerToken()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value(containsString("Студент")));
    }

    @Test
    @DisplayName("✓ Список усіх студентів → 200 OK зі списком")
    void getAllStudents_Returns200WithList() throws Exception {
        mockMvc.perform(get("/api/students")
                        .header("Authorization", bearerToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$[0].studentId").isNumber());
    }

    @Test
    @DisplayName("✓ Студенти за групою → 200 OK зі списком")
    void getStudentsByGroup_ValidGroupId_Returns200() throws Exception {
        mockMvc.perform(get("/api/students/group/" + testGroup.getGroupId())
                        .header("Authorization", bearerToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$[0].email").value("test.student@test.edu"));
    }

    @Test
    @DisplayName("✓ Пошук за ім'ям — збіг є → 200 OK з результатами")
    void searchStudents_MatchingName_ReturnsResults() throws Exception {
        mockMvc.perform(get("/api/students/search")
                        .header("Authorization", bearerToken())
                        .param("name", "Тест"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));
    }

    @Test
    @DisplayName("✓ Пошук за ім'ям — немає збігів → 200 OK з порожнім списком")
    void searchStudents_NoMatch_ReturnsEmptyList() throws Exception {
        mockMvc.perform(get("/api/students/search")
                        .header("Authorization", bearerToken())
                        .param("name", "ЗовсімВідсутній12345"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    @DisplayName("✗ Пошук без авторизації → 401 Unauthorized")
    void searchStudents_NoAuth_Returns401() throws Exception {
        mockMvc.perform(get("/api/students/search")
                        .param("name", "Тест"))
                .andExpect(status().isUnauthorized());
    }

    // ========== US-4: ОНОВЛЕННЯ ДАНИХ СТУДЕНТА ==========

    @Test
    @DisplayName("✓ Оновлення студента з валідними даними → 200 OK")
    void updateStudent_ValidData_Returns200() throws Exception {
        CreateStudentRequest updateRequest = CreateStudentRequest.builder()
                .firstName("Оновлений")
                .lastName("Студентський")
                .email("test.student@test.edu")
                .dateOfBirth(LocalDate.of(2000, 6, 15))
                .enrollmentYear(2022)
                .groupId(testGroup.getGroupId())
                .password("newpass123")
                .build();

        mockMvc.perform(put("/api/students/" + testStudent.getStudentId())
                        .header("Authorization", bearerToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Оновлений"))
                .andExpect(jsonPath("$.lastName").value("Студентський"))
                .andExpect(jsonPath("$.enrollmentYear").value(2022));
    }

    @Test
    @DisplayName("✗ Оновлення неіснуючого студента → 404 Not Found")
    void updateStudent_NonexistentId_Returns404() throws Exception {
        CreateStudentRequest updateRequest = CreateStudentRequest.builder()
                .firstName("Оновлений")
                .lastName("Студент")
                .email("ghost@test.edu")
                .dateOfBirth(LocalDate.of(2000, 6, 15))
                .enrollmentYear(2021)
                .groupId(testGroup.getGroupId())
                .password("pass123456")
                .build();

        mockMvc.perform(put("/api/students/99999")
                        .header("Authorization", bearerToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(updateRequest)))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("✗ Оновлення з невалідними даними (порожнє прізвище) → 400 Bad Request")
    void updateStudent_BlankLastName_Returns400() throws Exception {
        CreateStudentRequest updateRequest = CreateStudentRequest.builder()
                .firstName("Оновлений")
                .lastName("")
                .email("test.student@test.edu")
                .dateOfBirth(LocalDate.of(2000, 6, 15))
                .enrollmentYear(2021)
                .groupId(testGroup.getGroupId())
                .password("pass123456")
                .build();

        mockMvc.perform(put("/api/students/" + testStudent.getStudentId())
                        .header("Authorization", bearerToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(updateRequest)))
                .andExpect(status().isBadRequest());
    }

    // ========== US-5: ВИДАЛЕННЯ СТУДЕНТА ==========

    @Test
    @DisplayName("✓ Видалення існуючого студента → 204 No Content")
    void deleteStudent_ExistingId_Returns204() throws Exception {
        mockMvc.perform(delete("/api/students/" + testStudent.getStudentId())
                        .header("Authorization", bearerToken()))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("✗ Видалення неіснуючого студента → 404 Not Found")
    void deleteStudent_NonexistentId_Returns404() throws Exception {
        mockMvc.perform(delete("/api/students/99999")
                        .header("Authorization", bearerToken()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value(containsString("Студент")));
    }

    @Test
    @DisplayName("✗ Видалення без авторизації → 401 Unauthorized")
    void deleteStudent_NoAuth_Returns401() throws Exception {
        mockMvc.perform(delete("/api/students/" + testStudent.getStudentId()))
                .andExpect(status().isUnauthorized());
    }

    // ========== US-6: РОЗРАХУНОК GPA СТУДЕНТА ==========

    @Test
    @DisplayName("✓ GPA студента без оцінок → 200 OK, GPA = 0.0")
    void calculateGPA_StudentWithNoGrades_ReturnsZero() throws Exception {
        mockMvc.perform(get("/api/students/" + testStudent.getStudentId() + "/gpa")
                        .header("Authorization", bearerToken()))
                .andExpect(status().isOk())
                .andExpect(content().string("0.0"));
    }

    @Test
    @DisplayName("✓ GPA студента з оцінками → 200 OK, зважений GPA")
    void calculateGPA_StudentWithGrades_ReturnsWeightedGPA() throws Exception {
        createTestGrade(90.0); // course credits = 5, score = 90
        // Flush to DB and clear first-level cache so service loads fresh entity with grades
        entityManager.flush();
        entityManager.clear();

        mockMvc.perform(get("/api/students/" + testStudent.getStudentId() + "/gpa")
                        .header("Authorization", bearerToken()))
                .andExpect(status().isOk())
                .andExpect(content().string("90.0")); // 90 * 5 / 5 = 90.0
    }

    @Test
    @DisplayName("✗ GPA неіснуючого студента → 404 Not Found")
    void calculateGPA_NonexistentStudent_Returns404() throws Exception {
        mockMvc.perform(get("/api/students/99999/gpa")
                        .header("Authorization", bearerToken()))
                .andExpect(status().isNotFound());
    }
}
