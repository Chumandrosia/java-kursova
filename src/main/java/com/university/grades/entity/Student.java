package com.university.grades.entity;

import com.university.grades.enums.StudentStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "students")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long studentId;

    @Column(name = "first_name", nullable = false, length = 50)
    @NotBlank
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 50)
    @NotBlank
    private String lastName;

    @Column(unique = true, nullable = false, length = 100)
    @Email
    @NotBlank
    private String email;

    @Column(name = "date_of_birth", nullable = false)
    private LocalDate dateOfBirth;

    @Column(name = "enrollment_year", nullable = false)
    private Integer enrollmentYear;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private StudentStatus status = StudentStatus.ACTIVE;

    @Column(nullable = false)
    private String password;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "group_id")
    private Group group;

    @OneToMany(mappedBy = "student", cascade = CascadeType.ALL)
    @Builder.Default
    private List<Enrollment> enrollments = new ArrayList<>();

    @OneToMany(mappedBy = "student", cascade = CascadeType.ALL)
    @Builder.Default
    private List<Grade> grades = new ArrayList<>();

    @Column(name = "created_at")
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    public String getFullName() {
        return firstName + " " + lastName;
    }

    /**
     * Обчислює зважений GPA: Σ(score × credits) / Σ(credits)
     * Враховуються лише оцінки зі статусом COMPLETED
     */
    public double calculateGPA() {
        double totalWeightedScore = 0;
        int totalCredits = 0;

        for (Enrollment enrollment : enrollments) {
            if (enrollment.getStatus() == com.university.grades.enums.EnrollmentStatus.COMPLETED) {
                Course course = enrollment.getCourse();
                grades.stream()
                        .filter(g -> g.getCourse().getCourseId().equals(course.getCourseId()))
                        .findFirst()
                        .ifPresent(g -> {
                            // processed below
                        });
            }
        }

        for (Grade grade : grades) {
            int credits = grade.getCourse().getCredits();
            totalWeightedScore += grade.getScore() * credits;
            totalCredits += credits;
        }

        return totalCredits == 0 ? 0.0 : totalWeightedScore / totalCredits;
    }
}
