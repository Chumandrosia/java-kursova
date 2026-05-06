package com.university.grades.controller;

import com.university.grades.dto.*;
import com.university.grades.service.GradeService;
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
@RequestMapping("/api/grades")
@RequiredArgsConstructor
@Tag(name = "Оцінки", description = "Управління оцінками студентів: виставлення, перегляд, оновлення та видалення")
@SecurityRequirement(name = "bearerAuth")
public class GradeController {

    private final GradeService gradeService;

    @PostMapping
    @Operation(
        summary = "Виставити оцінку",
        description = "Викладач виставляє оцінку студенту за курс. Студент повинен бути записаний на курс."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Оцінку успішно виставлено",
                content = @Content(schema = @Schema(implementation = GradeResponse.class))),
        @ApiResponse(responseCode = "400", description = "Невалідні дані або студент не записаний на курс", content = @Content),
        @ApiResponse(responseCode = "404", description = "Студента, курс або викладача не знайдено", content = @Content),
        @ApiResponse(responseCode = "401", description = "Не авторизовано", content = @Content)
    })
    public ResponseEntity<GradeResponse> assignGrade(
            @Valid @RequestBody AssignGradeRequest request,
            @Parameter(description = "ID викладача, що виставляє оцінку", example = "1")
            @RequestParam Long teacherId) {
        GradeResponse response = gradeService.assignGrade(request, teacherId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Отримати оцінку за ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Оцінку знайдено",
                content = @Content(schema = @Schema(implementation = GradeResponse.class))),
        @ApiResponse(responseCode = "404", description = "Оцінку не знайдено", content = @Content),
        @ApiResponse(responseCode = "401", description = "Не авторизовано", content = @Content)
    })
    public ResponseEntity<GradeResponse> getGrade(
            @Parameter(description = "ID оцінки", example = "1") @PathVariable Long id) {
        GradeResponse response = gradeService.getGradeById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/student/{studentId}")
    @Operation(summary = "Оцінки студента", description = "Повертає всі оцінки вказаного студента по всіх курсах")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Список оцінок студента",
                content = @Content(array = @ArraySchema(schema = @Schema(implementation = GradeResponse.class)))),
        @ApiResponse(responseCode = "404", description = "Студента не знайдено", content = @Content),
        @ApiResponse(responseCode = "401", description = "Не авторизовано", content = @Content)
    })
    public ResponseEntity<List<GradeResponse>> getGradesByStudent(
            @Parameter(description = "ID студента", example = "1") @PathVariable Long studentId) {
        List<GradeResponse> grades = gradeService.getGradesByStudent(studentId);
        return ResponseEntity.ok(grades);
    }

    @GetMapping("/course/{courseId}")
    @Operation(summary = "Оцінки за курсом", description = "Повертає всі оцінки студентів на вказаному курсі")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Список оцінок курсу",
                content = @Content(array = @ArraySchema(schema = @Schema(implementation = GradeResponse.class)))),
        @ApiResponse(responseCode = "404", description = "Курс не знайдено", content = @Content),
        @ApiResponse(responseCode = "401", description = "Не авторизовано", content = @Content)
    })
    public ResponseEntity<List<GradeResponse>> getGradesByCourse(
            @Parameter(description = "ID курсу", example = "1") @PathVariable Long courseId) {
        List<GradeResponse> grades = gradeService.getGradesByCourse(courseId);
        return ResponseEntity.ok(grades);
    }

    @PutMapping("/{id}")
    @Operation(
        summary = "Оновити оцінку",
        description = "Змінює бал студента. Зміна логується в журналі (GradeLog) разом з причиною та ID викладача."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Оцінку успішно оновлено",
                content = @Content(schema = @Schema(implementation = GradeResponse.class))),
        @ApiResponse(responseCode = "404", description = "Оцінку або викладача не знайдено", content = @Content),
        @ApiResponse(responseCode = "400", description = "Невалідний бал (має бути 0-100)", content = @Content),
        @ApiResponse(responseCode = "401", description = "Не авторизовано", content = @Content)
    })
    public ResponseEntity<GradeResponse> updateGrade(
            @Parameter(description = "ID оцінки", example = "1") @PathVariable Long id,
            @Parameter(description = "Новий бал (0-100)", example = "95.0") @RequestParam Double newScore,
            @Parameter(description = "Причина зміни оцінки", example = "Виправлення помилки перевірки") @RequestParam String reason,
            @Parameter(description = "ID викладача, що вносить зміну", example = "1") @RequestParam Long teacherId) {
        GradeResponse response = gradeService.updateGrade(id, newScore, reason, teacherId);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Видалити оцінку")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Оцінку успішно видалено"),
        @ApiResponse(responseCode = "404", description = "Оцінку не знайдено", content = @Content),
        @ApiResponse(responseCode = "401", description = "Не авторизовано", content = @Content)
    })
    public ResponseEntity<Void> deleteGrade(
            @Parameter(description = "ID оцінки", example = "1") @PathVariable Long id) {
        gradeService.deleteGrade(id);
        return ResponseEntity.noContent().build();
    }
}
