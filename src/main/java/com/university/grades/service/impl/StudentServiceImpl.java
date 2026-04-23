package com.university.grades.service.impl;

import com.university.grades.dto.*;
import com.university.grades.entity.*;
import com.university.grades.enums.StudentStatus;
import com.university.grades.exception.*;
import com.university.grades.repository.*;
import com.university.grades.service.StudentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;
    private final GroupRepository groupRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public StudentResponse createStudent(CreateStudentRequest request) {
        log.info("Creating student: {}", request.getEmail());

        if (studentRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("Email вже використовується");
        }

        Group group = groupRepository.findById(request.getGroupId())
                .orElseThrow(() -> new ResourceNotFoundException("Група не знайдена"));

        Student student = Student.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .dateOfBirth(request.getDateOfBirth())
                .enrollmentYear(request.getEnrollmentYear())
                .status(StudentStatus.ACTIVE)
                .password(passwordEncoder.encode(request.getPassword()))
                .group(group)
                .createdAt(LocalDateTime.now())
                .build();

        Student saved = studentRepository.save(student);
        log.info("Student created with ID: {}", saved.getStudentId());

        return mapToResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public StudentResponse getStudentById(Long id) {
        Student student = getStudentEntity(id);
        return mapToResponse(student);
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentResponse> getAllStudents() {
        return studentRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentResponse> getStudentsByGroup(Long groupId) {
        return studentRepository.findByGroup_GroupId(groupId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentResponse> searchStudentsByName(String name) {
        return studentRepository.searchByName(name).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public StudentResponse updateStudent(Long id, CreateStudentRequest request) {
        Student student = getStudentEntity(id);

        student.setFirstName(request.getFirstName());
        student.setLastName(request.getLastName());
        student.setEnrollmentYear(request.getEnrollmentYear());

        if (request.getGroupId() != null) {
            Group group = groupRepository.findById(request.getGroupId())
                    .orElseThrow(() -> new ResourceNotFoundException("Група не знайдена"));
            student.setGroup(group);
        }

        Student updated = studentRepository.save(student);
        log.info("Student updated: {}", id);

        return mapToResponse(updated);
    }

    @Override
    public void deleteStudent(Long id) {
        if (!studentRepository.existsById(id)) {
            throw new ResourceNotFoundException("Студент не знайдений");
        }
        studentRepository.deleteById(id);
        log.info("Student deleted: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public Double calculateGPA(Long studentId) {
        Student student = getStudentEntity(studentId);
        return student.calculateGPA();
    }

    @Override
    @Transactional(readOnly = true)
    public Student getStudentEntity(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Студент не знайдений"));
    }

    private StudentResponse mapToResponse(Student student) {
        return StudentResponse.builder()
                .studentId(student.getStudentId())
                .firstName(student.getFirstName())
                .lastName(student.getLastName())
                .email(student.getEmail())
                .dateOfBirth(student.getDateOfBirth())
                .enrollmentYear(student.getEnrollmentYear())
                .status(student.getStatus())
                .groupName(student.getGroup() != null ? student.getGroup().getGroupName() : null)
                .createdAt(student.getCreatedAt())
                .gpa(student.calculateGPA())
                .build();
    }
}
