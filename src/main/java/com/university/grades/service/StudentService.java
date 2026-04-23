package com.university.grades.service;

import com.university.grades.dto.*;
import com.university.grades.entity.Student;

import java.util.List;

public interface StudentService {

    StudentResponse createStudent(CreateStudentRequest request);

    StudentResponse getStudentById(Long id);

    List<StudentResponse> getAllStudents();

    List<StudentResponse> getStudentsByGroup(Long groupId);

    List<StudentResponse> searchStudentsByName(String name);

    StudentResponse updateStudent(Long id, CreateStudentRequest request);

    void deleteStudent(Long id);

    Double calculateGPA(Long studentId);

    Student getStudentEntity(Long id);
}
