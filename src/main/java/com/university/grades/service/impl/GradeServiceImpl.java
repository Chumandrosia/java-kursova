package com.university.grades.service.impl;

import com.university.grades.dto.*;
import com.university.grades.entity.*;
import com.university.grades.exception.*;
import com.university.grades.repository.*;
import com.university.grades.service.GradeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class GradeServiceImpl implements GradeService {

    private final GradeRepository gradeRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final TeacherRepository teacherRepository;
    private final EnrollmentRepository enrollmentRepository;

    @Override
    public GradeResponse assignGrade(AssignGradeRequest request, Long teacherId) {
        log.info("Assigning grade for student: {} in course: {}", 
                request.getStudentId(), request.getCourseId());

        // Перевірка існування студента
        Student student = studentRepository.findById(request.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Студент не знайдений"));

        // Перевірка існування курсу
        Course course = courseRepository.findById(request.getCourseId())
                .orElseThrow(() -> new ResourceNotFoundException("Курс не знайдений"));

        // Перевірка викладача
        Teacher teacher = teacherRepository.findById(teacherId)
                .orElseThrow(() -> new ResourceNotFoundException("Викладач не знайдений"));

        // Перевірка, чи викладач закріплений за курсом
        boolean isTeacherAssigned = course.getTeachers().stream()
                .anyMatch(t -> t.getTeacherId().equals(teacherId));
        if (!isTeacherAssigned) {
            throw new BusinessException("Ви не є викладачем цього курсу");
        }

        // Перевірка, чи студент зарахований на курс
        boolean isEnrolled = enrollmentRepository
                .existsByStudent_StudentIdAndCourse_CourseId(
                        request.getStudentId(), request.getCourseId());
        if (!isEnrolled) {
            throw new BusinessException("Студент не зарахований на цей курс");
        }

        // Перевірка, чи вже існує оцінка
        if (gradeRepository.existsByStudent_StudentIdAndCourse_CourseId(
                request.getStudentId(), request.getCourseId())) {
            throw new BusinessException("Оцінка для цього студента вже існує. " +
                    "Використайте оновлення оцінки");
        }

        // Створення оцінки
        Grade grade = Grade.builder()
                .student(student)
                .course(course)
                .teacher(teacher)
                .score(request.getScore())
                .comment(request.getComment())
                .gradeDate(LocalDateTime.now())
                .build();

        Grade saved = gradeRepository.save(grade);
        log.info("Grade assigned with ID: {}", saved.getGradeId());

        return mapToResponse(saved);
    }

    @Override
    public GradeResponse updateGrade(Long gradeId, Double newScore, String reason, Long teacherId) {
        log.info("Updating grade: {}", gradeId);

        Grade grade = getGradeEntity(gradeId);
        Teacher teacher = teacherRepository.findById(teacherId)
                .orElseThrow(() -> new ResourceNotFoundException("Викладач не знайдений"));

        // Перевірка прав викладача
        boolean canUpdate = grade.getCourse().getTeachers().stream()
                .anyMatch(t -> t.getTeacherId().equals(teacherId));
        if (!canUpdate) {
            throw new BusinessException("Ви не маєте прав оновлювати цю оцінку");
        }

        grade.update(newScore, reason, teacher);
        Grade updated = gradeRepository.save(grade);

        log.info("Grade updated: {}", gradeId);
        return mapToResponse(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public GradeResponse getGradeById(Long id) {
        Grade grade = getGradeEntity(id);
        return mapToResponse(grade);
    }

    @Override
    @Transactional(readOnly = true)
    public List<GradeResponse> getGradesByStudent(Long studentId) {
        return gradeRepository.findByStudent_StudentId(studentId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<GradeResponse> getGradesByCourse(Long courseId) {
        return gradeRepository.findByCourse_CourseId(courseId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteGrade(Long id) {
        if (!gradeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Оцінка не знайдена");
        }
        gradeRepository.deleteById(id);
        log.info("Grade deleted: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public Grade getGradeEntity(Long id) {
        return gradeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Оцінка не знайдена"));
    }

    private GradeResponse mapToResponse(Grade grade) {
        return GradeResponse.builder()
                .gradeId(grade.getGradeId())
                .studentId(grade.getStudent().getStudentId())
                .studentName(grade.getStudent().getFullName())
                .courseId(grade.getCourse().getCourseId())
                .courseName(grade.getCourse().getCourseName())
                .courseCode(grade.getCourse().getCourseCode())
                .score(grade.getScore())
                .letterGrade(grade.getLetterGrade())
                .isPassing(grade.isPassing())
                .gradeDate(grade.getGradeDate())
                .comment(grade.getComment())
                .teacherName(grade.getTeacher().getFullName())
                .build();
    }
}
