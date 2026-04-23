package com.university.grades.service;

import com.university.grades.dto.*;
import com.university.grades.entity.Course;

import java.util.List;

public interface CourseService {

    CourseResponse createCourse(CreateCourseRequest request);

    CourseResponse getCourseById(Long id);

    List<CourseResponse> getAllCourses();

    List<CourseResponse> getActiveCourses();

    CourseResponse updateCourse(Long id, CreateCourseRequest request);

    void deleteCourse(Long id);

    void archiveCourse(Long id);

    Course getCourseEntity(Long id);
}
