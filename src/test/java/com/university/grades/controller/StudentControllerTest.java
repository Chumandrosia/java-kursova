package com.university.grades.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.university.grades.dto.*;
import com.university.grades.enums.StudentStatus;
import com.university.grades.security.JwtService;
import com.university.grades.service.StudentService;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(StudentController.class)
@WithMockUser
class StudentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private StudentService studentService;

    @MockBean
    private JwtService jwtService;

    @MockBean
    private UserDetailsService userDetailsService;

    private CreateStudentRequest createRequest;
    private StudentResponse studentResponse;

    @BeforeEach
    void setUp() {
        createRequest = CreateStudentRequest.builder()
                .firstName("Іван")
                .lastName("Петров")
                .email("ivan@example.com")
                .dateOfBirth(LocalDate.of(2002, 5, 15))
                .enrollmentYear(2020)
                .groupId(1L)
                .password("password123")
                .build();

        studentResponse = StudentResponse.builder()
                .studentId(1L)
                .firstName("Іван")
                .lastName("Петров")
                .email("ivan@example.com")
                .dateOfBirth(LocalDate.of(2002, 5, 15))
                .enrollmentYear(2020)
                .status(StudentStatus.ACTIVE)
                .groupName("КН-21")
                .createdAt(LocalDateTime.now())
                .gpa(0.0)
                .build();
    }

    @Test
    void createStudent_ValidRequest_ReturnsCreated() throws Exception {
        // Arrange
        when(studentService.createStudent(any(CreateStudentRequest.class)))
                .thenReturn(studentResponse);

        // Act & Assert
        mockMvc.perform(post("/api/students")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.studentId").value(1))
                .andExpect(jsonPath("$.email").value("ivan@example.com"));

        verify(studentService).createStudent(any(CreateStudentRequest.class));
    }

    @Test
    void getStudent_ExistingId_ReturnsStudent() throws Exception {
        // Arrange
        when(studentService.getStudentById(1L)).thenReturn(studentResponse);

        // Act & Assert
        mockMvc.perform(get("/api/students/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentId").value(1))
                .andExpect(jsonPath("$.firstName").value("Іван"));

        verify(studentService).getStudentById(1L);
    }

    @Test
    void getAllStudents_ReturnsListOfStudents() throws Exception {
        // Arrange
        when(studentService.getAllStudents()).thenReturn(List.of(studentResponse));

        // Act & Assert
        mockMvc.perform(get("/api/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].studentId").value(1));

        verify(studentService).getAllStudents();
    }

    @Test
    void deleteStudent_ExistingId_ReturnsNoContent() throws Exception {
        // Arrange
        doNothing().when(studentService).deleteStudent(1L);

        // Act & Assert
        mockMvc.perform(delete("/api/students/1")
                .with(csrf()))
                .andExpect(status().isNoContent());

        verify(studentService).deleteStudent(1L);
    }

    @Test
    void searchStudents_WithName_ReturnsMatchingStudents() throws Exception {
        // Arrange
        when(studentService.searchStudentsByName("Іван"))
                .thenReturn(List.of(studentResponse));

        // Act & Assert
        mockMvc.perform(get("/api/students/search")
                .param("name", "Іван"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].firstName").value("Іван"));

        verify(studentService).searchStudentsByName("Іван");
    }

    @Test
    void getStudentGPA_ExistingId_ReturnsGPA() throws Exception {
        // Arrange
        when(studentService.calculateGPA(1L)).thenReturn(82.5);

        // Act & Assert
        mockMvc.perform(get("/api/students/1/gpa"))
                .andExpect(status().isOk())
                .andExpect(content().string("82.5"));

        verify(studentService).calculateGPA(1L);
    }
}
