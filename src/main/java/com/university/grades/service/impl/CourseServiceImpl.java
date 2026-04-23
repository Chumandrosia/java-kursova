package com.university.grades.service.impl;

import com.university.grades.dto.*;
import com.university.grades.entity.Course;
import com.university.grades.exception.*;
import com.university.grades.repository.*;
import com.university.grades.service.CourseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class CourseServiceImpl implements CourseService {

    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;

    @Override
    public CourseResponse createCourse(CreateCourseRequest request) {
        log.info("Creating course: {}", request.getCourseCode());

        if (courseRepository.existsByCourseCode(request.getCourseCode())) {
            throw new BusinessException("Код курсу вже існує");
        }

        Course course = Course.builder()
                .courseCode(request.getCourseCode())
                .courseName(request.getCourseName())
                .credits(request.getCredits())
                .semester(request.getSemester())
                .academicYear(request.getAcademicYear())
                .isActive(true)
                .build();

        Course saved = courseRepository.save(course);
        log.info("Course created with ID: {}", saved.getCourseId());

        return mapToResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public CourseResponse getCourseById(Long id) {
        Course course = getCourseEntity(id);
        return mapToResponse(course);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourseResponse> getAllCourses() {
        return courseRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourseResponse> getActiveCourses() {
        return courseRepository.findByIsActiveTrue().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public CourseResponse updateCourse(Long id, CreateCourseRequest request) {
        Course course = getCourseEntity(id);

        course.setCourseName(request.getCourseName());
        course.setCredits(request.getCredits());
        course.setSemester(request.getSemester());
        course.setAcademicYear(request.getAcademicYear());

        Course updated = courseRepository.save(course);
        log.info("Course updated: {}", id);

        return mapToResponse(updated);
    }

    @Override
    public void deleteCourse(Long id) {
        if (!courseRepository.existsById(id)) {
            throw new ResourceNotFoundException("Курс не знайдений");
        }
        courseRepository.deleteById(id);
        log.info("Course deleted: {}", id);
    }

    @Override
    public void archiveCourse(Long id) {
        Course course = getCourseEntity(id);
        course.archive();
        courseRepository.save(course);
        log.info("Course archived: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public Course getCourseEntity(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Курс не знайдений"));
    }

    private CourseResponse mapToResponse(Course course) {
        long enrolledCount = enrollmentRepository.findByCourse_CourseId(course.getCourseId()).size();

        return CourseResponse.builder()
                .courseId(course.getCourseId())
                .courseCode(course.getCourseCode())
                .courseName(course.getCourseName())
                .credits(course.getCredits())
                .semester(course.getSemester())
                .academicYear(course.getAcademicYear())
                .isActive(course.getIsActive())
                .averageScore(course.getAverageScore())
                .passRate(course.getPassRate())
                .enrolledCount((int) enrolledCount)
                .build();
    }
}
