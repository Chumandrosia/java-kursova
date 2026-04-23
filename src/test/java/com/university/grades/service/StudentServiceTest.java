package com.university.grades.service;

import com.university.grades.dto.*;
import com.university.grades.entity.*;
import com.university.grades.enums.StudentStatus;
import com.university.grades.exception.*;
import com.university.grades.repository.*;
import com.university.grades.service.impl.StudentServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private GroupRepository groupRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private StudentServiceImpl studentService;

    private Group testGroup;
    private Student testStudent;
    private CreateStudentRequest createRequest;

    @BeforeEach
    void setUp() {
        testGroup = Group.builder()
                .groupId(1L)
                .groupName("КН-21")
                .speciality("Комп'ютерні науки")
                .yearOfStudy(2)
                .build();

        testStudent = Student.builder()
                .studentId(1L)
                .firstName("Іван")
                .lastName("Петров")
                .email("ivan@example.com")
                .dateOfBirth(LocalDate.of(2002, 5, 15))
                .enrollmentYear(2020)
                .status(StudentStatus.ACTIVE)
                .password("encodedPassword")
                .group(testGroup)
                .createdAt(LocalDateTime.now())
                .grades(new ArrayList<>())
                .build();

        createRequest = CreateStudentRequest.builder()
                .firstName("Іван")
                .lastName("Петров")
                .email("ivan@example.com")
                .dateOfBirth(LocalDate.of(2002, 5, 15))
                .enrollmentYear(2020)
                .groupId(1L)
                .password("password123")
                .build();
    }

    @Test
    void createStudent_Success() {
        // Arrange
        when(studentRepository.existsByEmail(anyString())).thenReturn(false);
        when(groupRepository.findById(1L)).thenReturn(Optional.of(testGroup));
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
        when(studentRepository.save(any(Student.class))).thenReturn(testStudent);

        // Act
        StudentResponse response = studentService.createStudent(createRequest);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.getStudentId()).isEqualTo(1L);
        assertThat(response.getEmail()).isEqualTo("ivan@example.com");
        assertThat(response.getGroupName()).isEqualTo("КН-21");

        verify(studentRepository).existsByEmail("ivan@example.com");
        verify(groupRepository).findById(1L);
        verify(studentRepository).save(any(Student.class));
    }

    @Test
    void createStudent_EmailAlreadyExists_ThrowsException() {
        // Arrange
        when(studentRepository.existsByEmail(anyString())).thenReturn(true);

        // Act & Assert
        assertThatThrownBy(() -> studentService.createStudent(createRequest))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Email вже використовується");

        verify(studentRepository).existsByEmail("ivan@example.com");
        verify(studentRepository, never()).save(any());
    }

    @Test
    void createStudent_GroupNotFound_ThrowsException() {
        // Arrange
        when(studentRepository.existsByEmail(anyString())).thenReturn(false);
        when(groupRepository.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> studentService.createStudent(createRequest))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Група не знайдена");

        verify(groupRepository).findById(1L);
        verify(studentRepository, never()).save(any());
    }

    @Test
    void getStudentById_Success() {
        // Arrange
        when(studentRepository.findById(1L)).thenReturn(Optional.of(testStudent));

        // Act
        StudentResponse response = studentService.getStudentById(1L);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.getStudentId()).isEqualTo(1L);
        assertThat(response.getFirstName()).isEqualTo("Іван");
        assertThat(response.getLastName()).isEqualTo("Петров");

        verify(studentRepository).findById(1L);
    }

    @Test
    void getStudentById_NotFound_ThrowsException() {
        // Arrange
        when(studentRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> studentService.getStudentById(999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Студент не знайдений");

        verify(studentRepository).findById(999L);
    }

    @Test
    void getAllStudents_ReturnsListOfStudents() {
        // Arrange
        List<Student> students = List.of(testStudent);
        when(studentRepository.findAll()).thenReturn(students);

        // Act
        List<StudentResponse> responses = studentService.getAllStudents();

        // Assert
        assertThat(responses).hasSize(1);
        assertThat(responses.get(0).getStudentId()).isEqualTo(1L);

        verify(studentRepository).findAll();
    }

    @Test
    void deleteStudent_Success() {
        // Arrange
        when(studentRepository.existsById(1L)).thenReturn(true);

        // Act
        studentService.deleteStudent(1L);

        // Assert
        verify(studentRepository).existsById(1L);
        verify(studentRepository).deleteById(1L);
    }

    @Test
    void deleteStudent_NotFound_ThrowsException() {
        // Arrange
        when(studentRepository.existsById(999L)).thenReturn(false);

        // Act & Assert
        assertThatThrownBy(() -> studentService.deleteStudent(999L))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(studentRepository).existsById(999L);
        verify(studentRepository, never()).deleteById(any());
    }

    @Test
    void searchStudentsByName_ReturnsMatchingStudents() {
        // Arrange
        List<Student> students = List.of(testStudent);
        when(studentRepository.searchByName("Іван")).thenReturn(students);

        // Act
        List<StudentResponse> responses = studentService.searchStudentsByName("Іван");

        // Assert
        assertThat(responses).hasSize(1);
        assertThat(responses.get(0).getFirstName()).isEqualTo("Іван");

        verify(studentRepository).searchByName("Іван");
    }
}
