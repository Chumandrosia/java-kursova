package com.university.grades.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.university.grades.entity.*;
import com.university.grades.enums.EnrollmentStatus;
import com.university.grades.enums.StudentStatus;
import com.university.grades.repository.*;
import com.university.grades.security.JwtService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public abstract class BaseIntegrationTest {

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected ObjectMapper objectMapper;

    @Autowired
    protected JwtService jwtService;

    @Autowired
    protected PasswordEncoder passwordEncoder;

    @Autowired
    protected DepartmentRepository departmentRepository;

    @Autowired
    protected GroupRepository groupRepository;

    @Autowired
    protected TeacherRepository teacherRepository;

    @Autowired
    protected StudentRepository studentRepository;

    @Autowired
    protected CourseRepository courseRepository;

    @Autowired
    protected EnrollmentRepository enrollmentRepository;

    @Autowired
    protected GradeRepository gradeRepository;

    @Autowired
    protected EntityManager entityManager;

    protected Department testDepartment;
    protected Group testGroup;
    protected Teacher testTeacher;
    protected Student testStudent;
    protected Course testCourse;
    protected Enrollment testEnrollment;
    protected String authToken;

    @BeforeEach
    void setUpBase() {
        testDepartment = departmentRepository.save(Department.builder()
                .departmentName("Тестова кафедра")
                .faculty("Тестовий факультет")
                .build());

        testGroup = groupRepository.save(Group.builder()
                .groupName("ТТ-01")
                .speciality("Тестова спеціальність")
                .yearOfStudy(1)
                .department(testDepartment)
                .build());

        testTeacher = teacherRepository.save(Teacher.builder()
                .firstName("Тест")
                .lastName("Викладач")
                .email("test.teacher@test.edu")
                .academicDegree("Доцент")
                .password(passwordEncoder.encode("testpass123"))
                .department(testDepartment)
                .build());

        testStudent = studentRepository.save(Student.builder()
                .firstName("Тест")
                .lastName("Студент")
                .email("test.student@test.edu")
                .dateOfBirth(LocalDate.of(2000, 6, 15))
                .enrollmentYear(2020)
                .status(StudentStatus.ACTIVE)
                .password(passwordEncoder.encode("stupass123"))
                .group(testGroup)
                .createdAt(LocalDateTime.now())
                .build());

        testCourse = courseRepository.save(Course.builder()
                .courseCode("TST101")
                .courseName("Тестовий курс")
                .credits(5)
                .semester(1)
                .academicYear("2024/2025")
                .isActive(true)
                .teachers(new ArrayList<>(List.of(testTeacher)))
                .build());

        testEnrollment = enrollmentRepository.save(Enrollment.builder()
                .student(testStudent)
                .course(testCourse)
                .status(EnrollmentStatus.ACTIVE)
                .build());

        authToken = jwtService.generateToken(
                User.withUsername(testTeacher.getEmail())
                        .password(testTeacher.getPassword())
                        .authorities(List.of())
                        .build());
    }

    protected String bearerToken() {
        return "Bearer " + authToken;
    }

    protected String toJson(Object obj) throws Exception {
        return objectMapper.writeValueAsString(obj);
    }

    protected Grade createTestGrade(Double score) {
        return gradeRepository.save(Grade.builder()
                .student(testStudent)
                .course(testCourse)
                .teacher(testTeacher)
                .score(score)
                .comment("Тестова оцінка")
                .gradeDate(LocalDateTime.now())
                .changeLog(new ArrayList<>())
                .build());
    }
}
