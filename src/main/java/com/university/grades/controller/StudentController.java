package com.university.grades.controller;

import com.university.grades.dto.*;
import com.university.grades.service.StudentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
@Tag(name = "Студенти", description = "Управління студентами: створення, пошук, оновлення, видалення та розрахунок GPA")
@SecurityRequirement(name = "bearerAuth")
public class StudentController {

    private final StudentService studentService;

    @PostMapping
    @Operation(summary = "Створити студента", description = "Реєструє нового студента в системі")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Студента успішно створено",
                content = @Content(schema = @Schema(implementation = StudentResponse.class))),
        @ApiResponse(responseCode = "400", description = "Невалідні дані запиту", content = @Content),
        @ApiResponse(responseCode = "401", description = "Не авторизовано — потрібен Bearer токен", content = @Content)
    })
    public ResponseEntity<StudentResponse> createStudent(@Valid @RequestBody CreateStudentRequest request) {
        StudentResponse response = studentService.createStudent(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Отримати студента за ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Студента знайдено",
                content = @Content(schema = @Schema(implementation = StudentResponse.class))),
        @ApiResponse(responseCode = "404", description = "Студента не знайдено", content = @Content),
        @ApiResponse(responseCode = "401", description = "Не авторизовано", content = @Content)
    })
    public ResponseEntity<StudentResponse> getStudent(
            @Parameter(description = "ID студента", example = "1") @PathVariable Long id) {
        StudentResponse response = studentService.getStudentById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "Отримати всіх студентів", description = "Повертає список усіх студентів в системі")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Список студентів",
                content = @Content(array = @ArraySchema(schema = @Schema(implementation = StudentResponse.class)))),
        @ApiResponse(responseCode = "401", description = "Не авторизовано", content = @Content)
    })
    public ResponseEntity<List<StudentResponse>> getAllStudents() {
        List<StudentResponse> students = studentService.getAllStudents();
        return ResponseEntity.ok(students);
    }

    @GetMapping("/group/{groupId}")
    @Operation(summary = "Студенти за групою", description = "Повертає всіх студентів вказаної групи")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Список студентів групи",
                content = @Content(array = @ArraySchema(schema = @Schema(implementation = StudentResponse.class)))),
        @ApiResponse(responseCode = "404", description = "Групу не знайдено", content = @Content),
        @ApiResponse(responseCode = "401", description = "Не авторизовано", content = @Content)
    })
    public ResponseEntity<List<StudentResponse>> getStudentsByGroup(
            @Parameter(description = "ID групи", example = "1") @PathVariable Long groupId) {
        List<StudentResponse> students = studentService.getStudentsByGroup(groupId);
        return ResponseEntity.ok(students);
    }

    @GetMapping("/search")
    @Operation(summary = "Пошук студентів за ім'ям", description = "Пошук за частиною імені або прізвища (без урахування регістру)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Результати пошуку",
                content = @Content(array = @ArraySchema(schema = @Schema(implementation = StudentResponse.class)))),
        @ApiResponse(responseCode = "401", description = "Не авторизовано", content = @Content)
    })
    public ResponseEntity<List<StudentResponse>> searchStudents(
            @Parameter(description = "Рядок пошуку (ім'я або прізвище)", example = "Іван")
            @RequestParam String name) {
        List<StudentResponse> students = studentService.searchStudentsByName(name);
        return ResponseEntity.ok(students);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Оновити дані студента")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Дані успішно оновлено",
                content = @Content(schema = @Schema(implementation = StudentResponse.class))),
        @ApiResponse(responseCode = "404", description = "Студента не знайдено", content = @Content),
        @ApiResponse(responseCode = "400", description = "Невалідні дані", content = @Content),
        @ApiResponse(responseCode = "401", description = "Не авторизовано", content = @Content)
    })
    public ResponseEntity<StudentResponse> updateStudent(
            @Parameter(description = "ID студента", example = "1") @PathVariable Long id,
            @Valid @RequestBody CreateStudentRequest request) {
        StudentResponse response = studentService.updateStudent(id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Видалити студента")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Студента успішно видалено"),
        @ApiResponse(responseCode = "404", description = "Студента не знайдено", content = @Content),
        @ApiResponse(responseCode = "401", description = "Не авторизовано", content = @Content)
    })
    public ResponseEntity<Void> deleteStudent(
            @Parameter(description = "ID студента", example = "1") @PathVariable Long id) {
        studentService.deleteStudent(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/gpa")
    @Operation(summary = "Розрахувати GPA студента",
            description = "Обчислює середній бал (GPA) на основі всіх отриманих оцінок")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "GPA успішно розраховано",
                content = @Content(schema = @Schema(type = "number", format = "double", example = "3.75"))),
        @ApiResponse(responseCode = "404", description = "Студента не знайдено", content = @Content),
        @ApiResponse(responseCode = "401", description = "Не авторизовано", content = @Content)
    })
    public ResponseEntity<Double> getStudentGPA(
            @Parameter(description = "ID студента", example = "1") @PathVariable Long id) {
        Double gpa = studentService.calculateGPA(id);
        return ResponseEntity.ok(gpa);
    }
}
