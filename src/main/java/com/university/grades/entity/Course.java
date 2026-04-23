package com.university.grades.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "courses")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Course {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long courseId;

    @Column(name = "course_code", unique = true, nullable = false, length = 10)
    @NotBlank
    private String courseCode;

    @Column(name = "course_name", nullable = false, length = 100)
    @NotBlank
    private String courseName;

    @Column(nullable = false)
    @Min(1) @Max(10)
    private Integer credits;

    @Column(nullable = false)
    @Min(1) @Max(2)
    private Integer semester;

    @Column(name = "academic_year", nullable = false, length = 9)
    @NotBlank
    private String academicYear;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @ManyToMany
    @JoinTable(
        name = "course_teacher",
        joinColumns = @JoinColumn(name = "course_id"),
        inverseJoinColumns = @JoinColumn(name = "teacher_id")
    )
    @Builder.Default
    private List<Teacher> teachers = new ArrayList<>();

    @OneToMany(mappedBy = "course", cascade = CascadeType.ALL)
    @Builder.Default
    private List<Enrollment> enrollments = new ArrayList<>();

    @OneToMany(mappedBy = "course", cascade = CascadeType.ALL)
    @Builder.Default
    private List<Grade> grades = new ArrayList<>();

    public double getAverageScore() {
        return grades.stream()
                .mapToDouble(Grade::getScore)
                .average()
                .orElse(0.0);
    }

    public double getPassRate() {
        if (grades.isEmpty()) return 0.0;
        long passed = grades.stream().filter(Grade::isPassing).count();
        return (double) passed / grades.size() * 100;
    }

    public void archive() {
        this.isActive = false;
    }
}
