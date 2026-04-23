package com.university.grades.repository;

import com.university.grades.entity.Grade;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GradeRepository extends JpaRepository<Grade, Long> {

    List<Grade> findByStudent_StudentId(Long studentId);

    List<Grade> findByCourse_CourseId(Long courseId);

    Optional<Grade> findByStudent_StudentIdAndCourse_CourseId(Long studentId, Long courseId);

    boolean existsByStudent_StudentIdAndCourse_CourseId(Long studentId, Long courseId);

    @Query("SELECT g FROM Grade g WHERE g.student.studentId = :studentId " +
           "AND g.course.semester = :semester AND g.course.academicYear = :year")
    List<Grade> findByStudentSemesterAndYear(
            @Param("studentId") Long studentId,
            @Param("semester") Integer semester,
            @Param("year") String year);

    @Query("SELECT g FROM Grade g WHERE g.course.courseId = :courseId " +
           "ORDER BY g.score DESC")
    List<Grade> findByCourseOrderByScore(@Param("courseId") Long courseId);
}
