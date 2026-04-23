package com.university.grades.dto;

import com.university.grades.enums.StudentStatus;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentResponse {
    private Long studentId;
    private String firstName;
    private String lastName;
    private String email;
    private LocalDate dateOfBirth;
    private Integer enrollmentYear;
    private StudentStatus status;
    private String groupName;
    private LocalDateTime createdAt;
    private Double gpa;
}
