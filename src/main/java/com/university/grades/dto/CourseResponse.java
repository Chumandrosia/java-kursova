package com.university.grades.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CourseResponse {
    private Long courseId;
    private String courseCode;
    private String courseName;
    private Integer credits;
    private Integer semester;
    private String academicYear;
    private Boolean isActive;
    private Double averageScore;
    private Double passRate;
    private Integer enrolledCount;
}
