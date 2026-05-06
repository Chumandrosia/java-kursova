package com.university.grades.controller;

import com.university.grades.dto.*;
import com.university.grades.service.CourseService;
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
@RequestMapping("/api/courses")
@RequiredArgsConstructor
@Tag(name = "Курси", description = "Управління навчальними курсами: створення, оновлення, архівування та видалення")
@SecurityRequirement(name = "bearerAuth")
public class CourseController {

    private final CourseService courseService;

    @PostMapping
    @Operation(summary = "Створити курс", description = "Додає новий навчальний курс до системи")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Курс успішно створено",
                content = @Content(schema = @Schema(implementation = CourseResponse.class))),
        @ApiResponse(responseCode = "400", description = "Невалідні дані запиту", content = @Content),
        @ApiResponse(responseCode = "401", description = "Не авторизовано", content = @Content)
    })
    public ResponseEntity<CourseResponse> createCourse(@Valid @RequestBody CreateCourseRequest request) {
        CourseResponse response = courseService.createCourse(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Отримати курс за ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Курс знайдено",
                content = @Content(schema = @Schema(implementation = CourseResponse.class))),
        @ApiResponse(responseCode = "404", description = "Курс не знайдено", content = @Content),
        @ApiResponse(responseCode = "401", description = "Не авторизовано", content = @Content)
    })
    public ResponseEntity<CourseResponse> getCourse(
            @Parameter(description = "ID курсу", example = "1") @PathVariable Long id) {
        CourseResponse response = courseService.getCourseById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "Отримати всі курси", description = "Повертає повний список усіх курсів (активних і архівованих)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Список курсів",
                content = @Content(array = @ArraySchema(schema = @Schema(implementation = CourseResponse.class)))),
        @ApiResponse(responseCode = "401", description = "Не авторизовано", content = @Content)
    })
    public ResponseEntity<List<CourseResponse>> getAllCourses() {
        List<CourseResponse> courses = courseService.getAllCourses();
        return ResponseEntity.ok(courses);
    }

    @GetMapping("/active")
    @Operation(summary = "Отримати активні курси", description = "Повертає лише курси зі статусом isActive=true")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Список активних курсів",
                content = @Content(array = @ArraySchema(schema = @Schema(implementation = CourseResponse.class)))),
        @ApiResponse(responseCode = "401", description = "Не авторизовано", content = @Content)
    })
    public ResponseEntity<List<CourseResponse>> getActiveCourses() {
        List<CourseResponse> courses = courseService.getActiveCourses();
        return ResponseEntity.ok(courses);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Оновити курс", description = "Змінює дані існуючого курсу")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Курс успішно оновлено",
                content = @Content(schema = @Schema(implementation = CourseResponse.class))),
        @ApiResponse(responseCode = "404", description = "Курс не знайдено", content = @Content),
        @ApiResponse(responseCode = "400", description = "Невалідні дані", content = @Content),
        @ApiResponse(responseCode = "401", description = "Не авторизовано", content = @Content)
    })
    public ResponseEntity<CourseResponse> updateCourse(
            @Parameter(description = "ID курсу", example = "1") @PathVariable Long id,
            @Valid @RequestBody CreateCourseRequest request) {
        CourseResponse response = courseService.updateCourse(id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Видалити курс")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Курс успішно видалено"),
        @ApiResponse(responseCode = "404", description = "Курс не знайдено", content = @Content),
        @ApiResponse(responseCode = "401", description = "Не авторизовано", content = @Content)
    })
    public ResponseEntity<Void> deleteCourse(
            @Parameter(description = "ID курсу", example = "1") @PathVariable Long id) {
        courseService.deleteCourse(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/archive")
    @Operation(summary = "Архівувати курс", description = "Переводить курс у статус неактивного (isActive=false). Курс більше не доступний для нових записів.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Курс успішно архівовано"),
        @ApiResponse(responseCode = "404", description = "Курс не знайдено", content = @Content),
        @ApiResponse(responseCode = "401", description = "Не авторизовано", content = @Content)
    })
    public ResponseEntity<Void> archiveCourse(
            @Parameter(description = "ID курсу", example = "1") @PathVariable Long id) {
        courseService.archiveCourse(id);
        return ResponseEntity.ok().build();
    }
}
