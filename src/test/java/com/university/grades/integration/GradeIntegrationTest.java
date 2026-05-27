package com.university.grades.integration;

import com.university.grades.dto.AssignGradeRequest;
import com.university.grades.entity.*;
import com.university.grades.enums.EnrollmentStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * US-12: Виставлення оцінки студенту
 * US-13: Оновлення оцінки з журналом змін
 * US-14: Перегляд оцінок студента
 * US-15: Перегляд оцінок курсу
 * US-16: Видалення оцінки
 */
@DisplayName("US-12-16: Управління оцінками")
class GradeIntegrationTest extends BaseIntegrationTest {

    // ========== US-12: ВИСТАВЛЕННЯ ОЦІНКИ ==========

    @Test
    @DisplayName("✓ Виставлення оцінки записаному студенту → 201 Created")
    void assignGrade_EnrolledStudentTeacherAssigned_Returns201() throws Exception {
        AssignGradeRequest request = AssignGradeRequest.builder()
                .studentId(testStudent.getStudentId())
                .courseId(testCourse.getCourseId())
                .score(88.0)
                .comment("Відмінна відповідь")
                .build();

        mockMvc.perform(post("/api/grades")
                        .header("Authorization", bearerToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request))
                        .param("teacherId", testTeacher.getTeacherId().toString()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.score").value(88.0))
                .andExpect(jsonPath("$.letterGrade").value("B"))
                .andExpect(jsonPath("$.isPassing").value(true))
                .andExpect(jsonPath("$.studentId").value(testStudent.getStudentId()))
                .andExpect(jsonPath("$.courseId").value(testCourse.getCourseId()))
                .andExpect(jsonPath("$.comment").value("Відмінна відповідь"))
                .andExpect(jsonPath("$.gradeId").isNumber());
    }

    @Test
    @DisplayName("✓ Виставлення незадовільної оцінки (< 60) → letterGrade = F, isPassing = false")
    void assignGrade_FailingScore_ReturnsCorrectLetterGrade() throws Exception {
        AssignGradeRequest request = AssignGradeRequest.builder()
                .studentId(testStudent.getStudentId())
                .courseId(testCourse.getCourseId())
                .score(45.0)
                .build();

        mockMvc.perform(post("/api/grades")
                        .header("Authorization", bearerToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request))
                        .param("teacherId", testTeacher.getTeacherId().toString()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.score").value(45.0))
                .andExpect(jsonPath("$.letterGrade").value("F"))
                .andExpect(jsonPath("$.isPassing").value(false));
    }

    @Test
    @DisplayName("✗ Студент не записаний на курс → 400 Bad Request")
    void assignGrade_StudentNotEnrolled_Returns400() throws Exception {
        // Створюємо курс, на який testStudent НЕ записаний
        Course anotherCourse = courseRepository.save(Course.builder()
                .courseCode("NOENRL1")
                .courseName("Курс без запису")
                .credits(3)
                .semester(2)
                .academicYear("2024/2025")
                .isActive(true)
                .teachers(List.of(testTeacher))
                .build());

        AssignGradeRequest request = AssignGradeRequest.builder()
                .studentId(testStudent.getStudentId())
                .courseId(anotherCourse.getCourseId())
                .score(75.0)
                .build();

        mockMvc.perform(post("/api/grades")
                        .header("Authorization", bearerToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request))
                        .param("teacherId", testTeacher.getTeacherId().toString()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("не зарахований")));
    }

    @Test
    @DisplayName("✗ Викладач не є викладачем цього курсу → 400 Bad Request")
    void assignGrade_TeacherNotAssignedToCourse_Returns400() throws Exception {
        // Створюємо іншого викладача, не прив'язаного до testCourse
        Teacher anotherTeacher = teacherRepository.save(Teacher.builder()
                .firstName("Інший")
                .lastName("Викладач")
                .email("other.teacher@test.edu")
                .academicDegree("Доцент")
                .password(passwordEncoder.encode("otherpass123"))
                .department(testDepartment)
                .build());

        AssignGradeRequest request = AssignGradeRequest.builder()
                .studentId(testStudent.getStudentId())
                .courseId(testCourse.getCourseId())
                .score(80.0)
                .build();

        mockMvc.perform(post("/api/grades")
                        .header("Authorization", bearerToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request))
                        .param("teacherId", anotherTeacher.getTeacherId().toString()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("не є викладачем")));
    }

    @Test
    @DisplayName("✗ Оцінка вже існує → 400 Bad Request")
    void assignGrade_GradeAlreadyExists_Returns400() throws Exception {
        createTestGrade(85.0); // попередньо створена оцінка

        AssignGradeRequest request = AssignGradeRequest.builder()
                .studentId(testStudent.getStudentId())
                .courseId(testCourse.getCourseId())
                .score(90.0)
                .build();

        mockMvc.perform(post("/api/grades")
                        .header("Authorization", bearerToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request))
                        .param("teacherId", testTeacher.getTeacherId().toString()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("вже існує")));
    }

    @Test
    @DisplayName("✗ Оцінка виходить за межі (> 100) → 400 Bad Request (Bean Validation)")
    void assignGrade_ScoreAboveMax_Returns400() throws Exception {
        AssignGradeRequest request = AssignGradeRequest.builder()
                .studentId(testStudent.getStudentId())
                .courseId(testCourse.getCourseId())
                .score(150.0)
                .build();

        mockMvc.perform(post("/api/grades")
                        .header("Authorization", bearerToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request))
                        .param("teacherId", testTeacher.getTeacherId().toString()))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("✗ Від'ємна оцінка (< 0) → 400 Bad Request (Bean Validation)")
    void assignGrade_NegativeScore_Returns400() throws Exception {
        AssignGradeRequest request = AssignGradeRequest.builder()
                .studentId(testStudent.getStudentId())
                .courseId(testCourse.getCourseId())
                .score(-5.0)
                .build();

        mockMvc.perform(post("/api/grades")
                        .header("Authorization", bearerToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request))
                        .param("teacherId", testTeacher.getTeacherId().toString()))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("✗ Студент не знайдений → 404 Not Found")
    void assignGrade_StudentNotFound_Returns404() throws Exception {
        AssignGradeRequest request = AssignGradeRequest.builder()
                .studentId(99999L)
                .courseId(testCourse.getCourseId())
                .score(80.0)
                .build();

        mockMvc.perform(post("/api/grades")
                        .header("Authorization", bearerToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request))
                        .param("teacherId", testTeacher.getTeacherId().toString()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value(containsString("Студент")));
    }

    @Test
    @DisplayName("✗ Курс не знайдений → 404 Not Found")
    void assignGrade_CourseNotFound_Returns404() throws Exception {
        AssignGradeRequest request = AssignGradeRequest.builder()
                .studentId(testStudent.getStudentId())
                .courseId(99999L)
                .score(80.0)
                .build();

        mockMvc.perform(post("/api/grades")
                        .header("Authorization", bearerToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request))
                        .param("teacherId", testTeacher.getTeacherId().toString()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value(containsString("Курс")));
    }

    @Test
    @DisplayName("✗ Викладач не знайдений → 404 Not Found")
    void assignGrade_TeacherNotFound_Returns404() throws Exception {
        AssignGradeRequest request = AssignGradeRequest.builder()
                .studentId(testStudent.getStudentId())
                .courseId(testCourse.getCourseId())
                .score(80.0)
                .build();

        mockMvc.perform(post("/api/grades")
                        .header("Authorization", bearerToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request))
                        .param("teacherId", "99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value(containsString("Викладач")));
    }

    @Test
    @DisplayName("✗ Виставлення оцінки без авторизації → 401 Unauthorized")
    void assignGrade_NoAuth_Returns401() throws Exception {
        AssignGradeRequest request = AssignGradeRequest.builder()
                .studentId(testStudent.getStudentId())
                .courseId(testCourse.getCourseId())
                .score(80.0)
                .build();

        mockMvc.perform(post("/api/grades")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request))
                        .param("teacherId", testTeacher.getTeacherId().toString()))
                .andExpect(status().isUnauthorized());
    }

    // ========== US-13: ОНОВЛЕННЯ ОЦІНКИ З ЖУРНАЛОМ ЗМІН ==========

    @Test
    @DisplayName("✓ Оновлення оцінки авторизованим викладачем → 200 OK, новий бал")
    void updateGrade_ValidData_Returns200WithUpdatedScore() throws Exception {
        Grade grade = createTestGrade(75.0);

        mockMvc.perform(put("/api/grades/" + grade.getGradeId())
                        .header("Authorization", bearerToken())
                        .param("newScore", "95.0")
                        .param("reason", "Виправлення після перевірки апеляції")
                        .param("teacherId", testTeacher.getTeacherId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.score").value(95.0))
                .andExpect(jsonPath("$.letterGrade").value("A"))
                .andExpect(jsonPath("$.isPassing").value(true));
    }

    @Test
    @DisplayName("✓ Оновлення оцінки — перевірка коректної буквеної оцінки після зниження")
    void updateGrade_ScoreDecreased_LetterGradeUpdated() throws Exception {
        Grade grade = createTestGrade(95.0); // A

        mockMvc.perform(put("/api/grades/" + grade.getGradeId())
                        .header("Authorization", bearerToken())
                        .param("newScore", "65.0")
                        .param("reason", "Виявлено академічну нечесність")
                        .param("teacherId", testTeacher.getTeacherId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.score").value(65.0))
                .andExpect(jsonPath("$.letterGrade").value("D"))
                .andExpect(jsonPath("$.isPassing").value(true));
    }

    @Test
    @DisplayName("✗ Оновлення неіснуючої оцінки → 404 Not Found")
    void updateGrade_GradeNotFound_Returns404() throws Exception {
        mockMvc.perform(put("/api/grades/99999")
                        .header("Authorization", bearerToken())
                        .param("newScore", "90.0")
                        .param("reason", "Тестове оновлення")
                        .param("teacherId", testTeacher.getTeacherId().toString()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value(containsString("Оцінка")));
    }

    @Test
    @DisplayName("✗ Оновлення оцінки непризначеним викладачем → 400 Bad Request")
    void updateGrade_UnauthorizedTeacher_Returns400() throws Exception {
        Grade grade = createTestGrade(75.0);

        Teacher unauthorizedTeacher = teacherRepository.save(Teacher.builder()
                .firstName("Неавторизований")
                .lastName("Викладач")
                .email("unauth.teacher@test.edu")
                .academicDegree("Асистент")
                .password(passwordEncoder.encode("unauthpass"))
                .department(testDepartment)
                .build());

        mockMvc.perform(put("/api/grades/" + grade.getGradeId())
                        .header("Authorization", bearerToken())
                        .param("newScore", "90.0")
                        .param("reason", "Спроба несанкціонованої зміни")
                        .param("teacherId", unauthorizedTeacher.getTeacherId().toString()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("не маєте прав")));
    }

    @Test
    @DisplayName("✗ Оновлення без авторизації → 401 Unauthorized")
    void updateGrade_NoAuth_Returns401() throws Exception {
        Grade grade = createTestGrade(75.0);

        mockMvc.perform(put("/api/grades/" + grade.getGradeId())
                        .param("newScore", "90.0")
                        .param("reason", "Тест")
                        .param("teacherId", testTeacher.getTeacherId().toString()))
                .andExpect(status().isUnauthorized());
    }

    // ========== US-14: ПЕРЕГЛЯД ОЦІНОК СТУДЕНТА ==========

    @Test
    @DisplayName("✓ Оцінки студента з оцінками → 200 OK зі списком")
    void getGradesByStudent_StudentHasGrades_ReturnsList() throws Exception {
        createTestGrade(82.0);

        mockMvc.perform(get("/api/grades/student/" + testStudent.getStudentId())
                        .header("Authorization", bearerToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].studentId").value(testStudent.getStudentId()))
                .andExpect(jsonPath("$[0].score").value(82.0))
                .andExpect(jsonPath("$[0].letterGrade").value("B"));
    }

    @Test
    @DisplayName("✓ Оцінки студента без оцінок → 200 OK з порожнім списком")
    void getGradesByStudent_StudentHasNoGrades_ReturnsEmptyList() throws Exception {
        mockMvc.perform(get("/api/grades/student/" + testStudent.getStudentId())
                        .header("Authorization", bearerToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    @DisplayName("✗ Оцінки студента без авторизації → 401 Unauthorized")
    void getGradesByStudent_NoAuth_Returns401() throws Exception {
        mockMvc.perform(get("/api/grades/student/" + testStudent.getStudentId()))
                .andExpect(status().isUnauthorized());
    }

    // ========== US-15: ПЕРЕГЛЯД ОЦІНОК КУРСУ ==========

    @Test
    @DisplayName("✓ Оцінки курсу з оцінками → 200 OK зі списком")
    void getGradesByCourse_CourseHasGrades_ReturnsList() throws Exception {
        createTestGrade(77.0);

        mockMvc.perform(get("/api/grades/course/" + testCourse.getCourseId())
                        .header("Authorization", bearerToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].courseId").value(testCourse.getCourseId()))
                .andExpect(jsonPath("$[0].score").value(77.0))
                .andExpect(jsonPath("$[0].letterGrade").value("C"));
    }

    @Test
    @DisplayName("✓ Оцінки курсу без оцінок → 200 OK з порожнім списком")
    void getGradesByCourse_CourseHasNoGrades_ReturnsEmptyList() throws Exception {
        mockMvc.perform(get("/api/grades/course/" + testCourse.getCourseId())
                        .header("Authorization", bearerToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    @DisplayName("✓ Отримання оцінки за ID → 200 OK")
    void getGrade_ExistingId_Returns200() throws Exception {
        Grade grade = createTestGrade(91.0);

        mockMvc.perform(get("/api/grades/" + grade.getGradeId())
                        .header("Authorization", bearerToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.gradeId").value(grade.getGradeId()))
                .andExpect(jsonPath("$.score").value(91.0))
                .andExpect(jsonPath("$.letterGrade").value("A"))
                .andExpect(jsonPath("$.isPassing").value(true));
    }

    @Test
    @DisplayName("✗ Оцінка не знайдена → 404 Not Found")
    void getGrade_NonexistentId_Returns404() throws Exception {
        mockMvc.perform(get("/api/grades/99999")
                        .header("Authorization", bearerToken()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value(containsString("Оцінка")));
    }

    // ========== US-16: ВИДАЛЕННЯ ОЦІНКИ ==========

    @Test
    @DisplayName("✓ Видалення існуючої оцінки → 204 No Content")
    void deleteGrade_ExistingId_Returns204() throws Exception {
        Grade grade = createTestGrade(65.0);

        mockMvc.perform(delete("/api/grades/" + grade.getGradeId())
                        .header("Authorization", bearerToken()))
                .andExpect(status().isNoContent());

        // Перевіряємо, що оцінка дійсно видалена
        mockMvc.perform(get("/api/grades/" + grade.getGradeId())
                        .header("Authorization", bearerToken()))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("✗ Видалення неіснуючої оцінки → 404 Not Found")
    void deleteGrade_NonexistentId_Returns404() throws Exception {
        mockMvc.perform(delete("/api/grades/99999")
                        .header("Authorization", bearerToken()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value(containsString("Оцінка")));
    }

    @Test
    @DisplayName("✗ Видалення оцінки без авторизації → 401 Unauthorized")
    void deleteGrade_NoAuth_Returns401() throws Exception {
        Grade grade = createTestGrade(70.0);

        mockMvc.perform(delete("/api/grades/" + grade.getGradeId()))
                .andExpect(status().isUnauthorized());
    }

    // ========== ДОДАТКОВИЙ СЦЕНАРІЙ: Перевірка журналу змін (GradeLog) ==========

    @Test
    @DisplayName("✓ Після оновлення оцінки — старий бал замінено новим")
    void updateGrade_MultipleTimes_FinalScoreIsLast() throws Exception {
        Grade grade = createTestGrade(60.0);

        // Перше оновлення
        mockMvc.perform(put("/api/grades/" + grade.getGradeId())
                        .header("Authorization", bearerToken())
                        .param("newScore", "75.0")
                        .param("reason", "Перша корекція")
                        .param("teacherId", testTeacher.getTeacherId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.score").value(75.0));

        // Друге оновлення
        mockMvc.perform(put("/api/grades/" + grade.getGradeId())
                        .header("Authorization", bearerToken())
                        .param("newScore", "90.0")
                        .param("reason", "Друга корекція після апеляції")
                        .param("teacherId", testTeacher.getTeacherId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.score").value(90.0))
                .andExpect(jsonPath("$.letterGrade").value("A"));
    }

    @Test
    @DisplayName("✓ Студент, записаний на два курси, може отримати оцінки за обома")
    void assignGrade_TwoCourses_BothGradesAssigned() throws Exception {
        // Створюємо другий курс і записуємо студента
        Course secondCourse = courseRepository.save(Course.builder()
                .courseCode("TST202")
                .courseName("Другий тестовий курс")
                .credits(4)
                .semester(2)
                .academicYear("2024/2025")
                .isActive(true)
                .teachers(List.of(testTeacher))
                .build());

        enrollmentRepository.save(Enrollment.builder()
                .student(testStudent)
                .course(secondCourse)
                .status(EnrollmentStatus.ACTIVE)
                .build());

        // Оцінка за перший курс
        AssignGradeRequest request1 = AssignGradeRequest.builder()
                .studentId(testStudent.getStudentId())
                .courseId(testCourse.getCourseId())
                .score(85.0)
                .build();

        mockMvc.perform(post("/api/grades")
                        .header("Authorization", bearerToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request1))
                        .param("teacherId", testTeacher.getTeacherId().toString()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.score").value(85.0));

        // Оцінка за другий курс
        AssignGradeRequest request2 = AssignGradeRequest.builder()
                .studentId(testStudent.getStudentId())
                .courseId(secondCourse.getCourseId())
                .score(92.0)
                .build();

        mockMvc.perform(post("/api/grades")
                        .header("Authorization", bearerToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request2))
                        .param("teacherId", testTeacher.getTeacherId().toString()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.score").value(92.0));

        // Перевіряємо, що у студента тепер 2 оцінки
        mockMvc.perform(get("/api/grades/student/" + testStudent.getStudentId())
                        .header("Authorization", bearerToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }
}
