package com.university.grades.dto;

import lombok.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GradeResponse {
    private Long gradeId;
    private Long studentId;
    private String studentName;
    private Long courseId;
    private String courseName;
    private String courseCode;
    private Double score;
    private String letterGrade;
    private Boolean isPassing;
    private LocalDateTime gradeDate;
    private String comment;
    private String teacherName;
}
