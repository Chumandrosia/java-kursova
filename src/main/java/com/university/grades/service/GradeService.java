package com.university.grades.service;

import com.university.grades.dto.*;
import com.university.grades.entity.Grade;

import java.util.List;

public interface GradeService {

    GradeResponse assignGrade(AssignGradeRequest request, Long teacherId);

    GradeResponse updateGrade(Long gradeId, Double newScore, String reason, Long teacherId);

    GradeResponse getGradeById(Long id);

    List<GradeResponse> getGradesByStudent(Long studentId);

    List<GradeResponse> getGradesByCourse(Long courseId);

    void deleteGrade(Long id);

    Grade getGradeEntity(Long id);
}
