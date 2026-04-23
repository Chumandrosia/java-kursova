package com.university.grades.service;

import com.university.grades.dto.*;
import com.university.grades.entity.*;
import com.university.grades.exception.*;
import com.university.grades.repository.*;
import com.university.grades.service.impl.GradeServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GradeServiceTest {

    @Mock
    private GradeRepository gradeRepository;

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private TeacherRepository teacherRepository;

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @InjectMocks
    private GradeServiceImpl gradeService;

    private Student student;
    private Course course;
    private Teacher teacher;
    private Grade grade;
    private AssignGradeRequest assignRequest;

    @BeforeEach
    void setUp() {
        student = Student.builder()
                .studentId(1L)
                .firstName("Іван")
                .lastName("Петров")
                .email("ivan@example.com")
                .build();

        teacher = Teacher.builder()
                .teacherId(1L)
                .firstName("Олена")
                .lastName("Сидоренко")
                .email("teacher@example.com")
                .build();

        course = Course.builder()
                .courseId(1L)
                .courseCode("CS101")
                .courseName("Вступ до програмування")
                .credits(5)
                .teachers(new ArrayList<>(List.of(teacher)))
                .build();

        grade = Grade.builder()
                .gradeId(1L)
                .student(student)
                .course(course)
                .teacher(teacher)
                .score(85.0)
                .gradeDate(LocalDateTime.now())
                .changeLog(new ArrayList<>())
                .build();

        assignRequest = AssignGradeRequest.builder()
                .studentId(1L)
                .courseId(1L)
                .score(85.0)
                .comment("Відмінна робота")
                .build();
    }

    @Test
    void assignGrade_Success() {
        // Arrange
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(courseRepository.findById(1L)).thenReturn(Optional.of(course));
        when(teacherRepository.findById(1L)).thenReturn(Optional.of(teacher));
        when(enrollmentRepository.existsByStudent_StudentIdAndCourse_CourseId(1L, 1L))
                .thenReturn(true);
        when(gradeRepository.existsByStudent_StudentIdAndCourse_CourseId(1L, 1L))
                .thenReturn(false);
        when(gradeRepository.save(any(Grade.class))).thenReturn(grade);

        // Act
        GradeResponse response = gradeService.assignGrade(assignRequest, 1L);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.getScore()).isEqualTo(85.0);
        assertThat(response.getLetterGrade()).isEqualTo("B");
        assertThat(response.getIsPassing()).isTrue();

        verify(gradeRepository).save(any(Grade.class));
    }

    @Test
    void assignGrade_TeacherNotAssignedToCourse_ThrowsException() {
        // Arrange
        Teacher otherTeacher = Teacher.builder().teacherId(2L).build();
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(courseRepository.findById(1L)).thenReturn(Optional.of(course));
        when(teacherRepository.findById(2L)).thenReturn(Optional.of(otherTeacher));

        // Act & Assert
        assertThatThrownBy(() -> gradeService.assignGrade(assignRequest, 2L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("не є викладачем цього курсу");

        verify(gradeRepository, never()).save(any());
    }

    @Test
    void assignGrade_StudentNotEnrolled_ThrowsException() {
        // Arrange
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(courseRepository.findById(1L)).thenReturn(Optional.of(course));
        when(teacherRepository.findById(1L)).thenReturn(Optional.of(teacher));
        when(enrollmentRepository.existsByStudent_StudentIdAndCourse_CourseId(1L, 1L))
                .thenReturn(false);

        // Act & Assert
        assertThatThrownBy(() -> gradeService.assignGrade(assignRequest, 1L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("не зарахований на цей курс");

        verify(gradeRepository, never()).save(any());
    }

    @Test
    void assignGrade_GradeAlreadyExists_ThrowsException() {
        // Arrange
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(courseRepository.findById(1L)).thenReturn(Optional.of(course));
        when(teacherRepository.findById(1L)).thenReturn(Optional.of(teacher));
        when(enrollmentRepository.existsByStudent_StudentIdAndCourse_CourseId(1L, 1L))
                .thenReturn(true);
        when(gradeRepository.existsByStudent_StudentIdAndCourse_CourseId(1L, 1L))
                .thenReturn(true);

        // Act & Assert
        assertThatThrownBy(() -> gradeService.assignGrade(assignRequest, 1L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("вже існує");

        verify(gradeRepository, never()).save(any());
    }

    @Test
    void updateGrade_Success() {
        // Arrange
        when(gradeRepository.findById(1L)).thenReturn(Optional.of(grade));
        when(teacherRepository.findById(1L)).thenReturn(Optional.of(teacher));
        when(gradeRepository.save(any(Grade.class))).thenReturn(grade);

        // Act
        GradeResponse response = gradeService.updateGrade(1L, 90.0, "Виправлення", 1L);

        // Assert
        assertThat(response).isNotNull();
        verify(gradeRepository).save(any(Grade.class));
    }

    @Test
    void getGradesByStudent_ReturnsListOfGrades() {
        // Arrange
        List<Grade> grades = List.of(grade);
        when(gradeRepository.findByStudent_StudentId(1L)).thenReturn(grades);

        // Act
        List<GradeResponse> responses = gradeService.getGradesByStudent(1L);

        // Assert
        assertThat(responses).hasSize(1);
        assertThat(responses.get(0).getStudentId()).isEqualTo(1L);

        verify(gradeRepository).findByStudent_StudentId(1L);
    }

    @Test
    void getGradeById_NotFound_ThrowsException() {
        // Arrange
        when(gradeRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> gradeService.getGradeById(999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Оцінка не знайдена");
    }

    @Test
    void deleteGrade_Success() {
        // Arrange
        when(gradeRepository.existsById(1L)).thenReturn(true);

        // Act
        gradeService.deleteGrade(1L);

        // Assert
        verify(gradeRepository).deleteById(1L);
    }
}
