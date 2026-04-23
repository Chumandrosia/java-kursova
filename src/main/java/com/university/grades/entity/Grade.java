package com.university.grades.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "grades",
    uniqueConstraints = @UniqueConstraint(columnNames = {"student_id", "course_id"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Grade {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long gradeId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "teacher_id", nullable = false)
    private Teacher teacher;

    @Column(nullable = false)
    @DecimalMin("0.0") @DecimalMax("100.0")
    private Double score;

    @Column(name = "grade_date")
    @Builder.Default
    private LocalDateTime gradeDate = LocalDateTime.now();

    @Column(columnDefinition = "TEXT")
    private String comment;

    @OneToMany(mappedBy = "grade", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<GradeLog> changeLog = new ArrayList<>();

    /**
     * Конвертація числової оцінки в літерну:
     * 90-100 → A, 80-89 → B, 70-79 → C, 60-69 → D, <60 → F
     */
    public String getLetterGrade() {
        if (score >= 90) return "A";
        if (score >= 80) return "B";
        if (score >= 70) return "C";
        if (score >= 60) return "D";
        return "F";
    }

    public boolean isPassing() {
        return score >= 60.0;
    }

    public void update(Double newScore, String reason, Teacher updatingTeacher) {
        GradeLog log = GradeLog.builder()
                .grade(this)
                .previousScore(this.score)
                .newScore(newScore)
                .changedBy(updatingTeacher)
                .changeReason(reason)
                .changedAt(LocalDateTime.now())
                .build();
        this.changeLog.add(log);
        this.score = newScore;
        this.gradeDate = LocalDateTime.now();
        this.comment = reason;
    }
}
