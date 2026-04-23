package com.university.grades.controller;

import com.university.grades.dto.*;
import com.university.grades.service.GradeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/grades")
@RequiredArgsConstructor
public class GradeController {

    private final GradeService gradeService;

    @PostMapping
    public ResponseEntity<GradeResponse> assignGrade(
            @Valid @RequestBody AssignGradeRequest request,
            @RequestParam Long teacherId) {
        GradeResponse response = gradeService.assignGrade(request, teacherId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<GradeResponse> getGrade(@PathVariable Long id) {
        GradeResponse response = gradeService.getGradeById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<GradeResponse>> getGradesByStudent(@PathVariable Long studentId) {
        List<GradeResponse> grades = gradeService.getGradesByStudent(studentId);
        return ResponseEntity.ok(grades);
    }

    @GetMapping("/course/{courseId}")
    public ResponseEntity<List<GradeResponse>> getGradesByCourse(@PathVariable Long courseId) {
        List<GradeResponse> grades = gradeService.getGradesByCourse(courseId);
        return ResponseEntity.ok(grades);
    }

    @PutMapping("/{id}")
    public ResponseEntity<GradeResponse> updateGrade(
            @PathVariable Long id,
            @RequestParam Double newScore,
            @RequestParam String reason,
            @RequestParam Long teacherId) {
        GradeResponse response = gradeService.updateGrade(id, newScore, reason, teacherId);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteGrade(@PathVariable Long id) {
        gradeService.deleteGrade(id);
        return ResponseEntity.noContent().build();
    }
}
