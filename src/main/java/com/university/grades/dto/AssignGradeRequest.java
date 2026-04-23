package com.university.grades.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AssignGradeRequest {
    @NotNull(message = "ID студента обов'язковий")
    private Long studentId;

    @NotNull(message = "ID курсу обов'язковий")
    private Long courseId;

    @NotNull(message = "Оцінка обов'язкова")
    @DecimalMin(value = "0.0", message = "Оцінка не може бути меншою за 0")
    @DecimalMax(value = "100.0", message = "Оцінка не може перевищувати 100")
    private Double score;

    private String comment;
}
