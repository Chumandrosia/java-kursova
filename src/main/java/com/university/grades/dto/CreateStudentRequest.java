package com.university.grades.dto;

import com.university.grades.enums.StudentStatus;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateStudentRequest {
    @NotBlank(message = "Ім'я обов'язкове")
    private String firstName;

    @NotBlank(message = "Прізвище обов'язкове")
    private String lastName;

    @Email(message = "Невірний формат email")
    @NotBlank(message = "Email обов'язковий")
    private String email;

    @NotNull(message = "Дата народження обов'язкова")
    private LocalDate dateOfBirth;

    @NotNull(message = "Рік вступу обов'язковий")
    private Integer enrollmentYear;

    @NotNull(message = "Група обов'язкова")
    private Long groupId;

    @NotBlank(message = "Пароль обов'язковий")
    @Size(min = 6, message = "Пароль має містити мінімум 6 символів")
    private String password;
}
