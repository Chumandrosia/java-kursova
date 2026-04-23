package com.university.grades.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateCourseRequest {
    @NotBlank(message = "Код курсу обов'язковий")
    private String courseCode;

    @NotBlank(message = "Назва курсу обов'язкова")
    private String courseName;

    @NotNull(message = "Кількість кредитів обов'язкова")
    @Min(value = 1, message = "Мінімум 1 кредит")
    @Max(value = 10, message = "Максимум 10 кредитів")
    private Integer credits;

    @NotNull(message = "Семестр обов'язковий")
    @Min(value = 1, message = "Семестр 1 або 2")
    @Max(value = 2, message = "Семестр 1 або 2")
    private Integer semester;

    @NotBlank(message = "Навчальний рік обов'язковий")
    private String academicYear;
}
