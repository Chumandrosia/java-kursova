package com.university.grades.config;

import com.university.grades.entity.*;
import com.university.grades.enums.EnrollmentStatus;
import com.university.grades.enums.StudentStatus;
import com.university.grades.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
@Profile("!test")
public class DataInitializer implements CommandLineRunner {

    private final DepartmentRepository departmentRepository;
    private final GroupRepository groupRepository;
    private final TeacherRepository teacherRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final GradeRepository gradeRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        if (teacherRepository.count() > 0) {
            log.info("Database already initialized, skipping data seeding");
            return;
        }

        log.info("Initializing database with sample data...");

        String encodedPassword = passwordEncoder.encode("password123");

        // Departments
        Department deptCS = departmentRepository.save(Department.builder()
                .departmentName("Кафедра комп'ютерних наук")
                .faculty("Факультет інформаційних технологій")
                .build());

        Department deptMath = departmentRepository.save(Department.builder()
                .departmentName("Кафедра математики")
                .faculty("Факультет природничих наук")
                .build());

        // Groups
        Group groupKN21 = groupRepository.save(Group.builder()
                .groupName("КН-21").speciality("Комп'ютерні науки").yearOfStudy(2).department(deptCS).build());
        Group groupKN22 = groupRepository.save(Group.builder()
                .groupName("КН-22").speciality("Комп'ютерні науки").yearOfStudy(2).department(deptCS).build());
        Group groupMA21 = groupRepository.save(Group.builder()
                .groupName("МА-21").speciality("Прикладна математика").yearOfStudy(2).department(deptMath).build());

        // Teachers
        Teacher teacher1 = teacherRepository.save(Teacher.builder()
                .firstName("Олена").lastName("Сидоренко")
                .email("sidorenko@university.edu")
                .academicDegree("Доктор наук").password(encodedPassword).department(deptCS).build());
        Teacher teacher2 = teacherRepository.save(Teacher.builder()
                .firstName("Петро").lastName("Коваленко")
                .email("kovalenko@university.edu")
                .academicDegree("Кандидат наук").password(encodedPassword).department(deptCS).build());
        Teacher teacher3 = teacherRepository.save(Teacher.builder()
                .firstName("Марія").lastName("Шевченко")
                .email("shevchenko@university.edu")
                .academicDegree("Професор").password(encodedPassword).department(deptMath).build());

        // Students
        Student s1 = studentRepository.save(Student.builder()
                .firstName("Іван").lastName("Петров").email("petrov@student.edu")
                .dateOfBirth(LocalDate.of(2002, 5, 15)).enrollmentYear(2020)
                .status(StudentStatus.ACTIVE).password(encodedPassword).group(groupKN21).build());
        Student s2 = studentRepository.save(Student.builder()
                .firstName("Ольга").lastName("Іваненко").email("ivanenko@student.edu")
                .dateOfBirth(LocalDate.of(2003, 8, 22)).enrollmentYear(2021)
                .status(StudentStatus.ACTIVE).password(encodedPassword).group(groupKN21).build());
        Student s3 = studentRepository.save(Student.builder()
                .firstName("Андрій").lastName("Мельник").email("melnyk@student.edu")
                .dateOfBirth(LocalDate.of(2002, 11, 10)).enrollmentYear(2020)
                .status(StudentStatus.ACTIVE).password(encodedPassword).group(groupKN22).build());
        Student s4 = studentRepository.save(Student.builder()
                .firstName("Катерина").lastName("Бондаренко").email("bondarenko@student.edu")
                .dateOfBirth(LocalDate.of(2003, 3, 18)).enrollmentYear(2021)
                .status(StudentStatus.ACTIVE).password(encodedPassword).group(groupMA21).build());

        // Courses
        Course cs101 = courseRepository.save(Course.builder()
                .courseCode("CS101").courseName("Вступ до програмування")
                .credits(5).semester(1).academicYear("2024/2025").isActive(true)
                .teachers(List.of(teacher1)).build());
        Course cs201 = courseRepository.save(Course.builder()
                .courseCode("CS201").courseName("Структури даних")
                .credits(6).semester(2).academicYear("2024/2025").isActive(true)
                .teachers(List.of(teacher1)).build());
        Course ma101 = courseRepository.save(Course.builder()
                .courseCode("MA101").courseName("Математичний аналіз")
                .credits(5).semester(1).academicYear("2024/2025").isActive(true)
                .teachers(List.of(teacher3)).build());
        Course cs301 = courseRepository.save(Course.builder()
                .courseCode("CS301").courseName("Бази даних")
                .credits(5).semester(1).academicYear("2024/2025").isActive(true)
                .teachers(List.of(teacher2)).build());

        // Enrollments
        Enrollment e1 = enrollmentRepository.save(Enrollment.builder().student(s1).course(cs101).status(EnrollmentStatus.COMPLETED).build());
        enrollmentRepository.save(Enrollment.builder().student(s1).course(cs201).status(EnrollmentStatus.ACTIVE).build());
        enrollmentRepository.save(Enrollment.builder().student(s2).course(cs101).status(EnrollmentStatus.ACTIVE).build());
        Enrollment e4 = enrollmentRepository.save(Enrollment.builder().student(s3).course(cs101).status(EnrollmentStatus.COMPLETED).build());
        enrollmentRepository.save(Enrollment.builder().student(s3).course(cs301).status(EnrollmentStatus.ACTIVE).build());
        enrollmentRepository.save(Enrollment.builder().student(s4).course(ma101).status(EnrollmentStatus.ACTIVE).build());

        // Grades
        gradeRepository.save(Grade.builder().student(s1).course(cs101).teacher(teacher1).score(90.0).comment("Відмінна робота").build());
        gradeRepository.save(Grade.builder().student(s3).course(cs101).teacher(teacher1).score(85.0).comment("Дуже добре").build());
        gradeRepository.save(Grade.builder().student(s2).course(cs101).teacher(teacher1).score(75.0).comment("Добре").build());

        log.info("Sample data initialized: 2 departments, 3 groups, 3 teachers, 4 students, 4 courses, 6 enrollments, 3 grades");
    }
}
