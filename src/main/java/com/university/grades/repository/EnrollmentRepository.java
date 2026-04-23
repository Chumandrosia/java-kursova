package com.university.grades.repository;

import com.university.grades.entity.Enrollment;
import com.university.grades.enums.EnrollmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    Optional<Enrollment> findByStudent_StudentIdAndCourse_CourseId(Long studentId, Long courseId);

    boolean existsByStudent_StudentIdAndCourse_CourseId(Long studentId, Long courseId);

    List<Enrollment> findByStudent_StudentId(Long studentId);

    List<Enrollment> findByCourse_CourseId(Long courseId);

    List<Enrollment> findByCourse_CourseIdAndStatus(Long courseId, EnrollmentStatus status);
}
