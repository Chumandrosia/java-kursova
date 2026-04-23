-- Departments
INSERT INTO departments (department_id, department_name, faculty) VALUES
(1, 'Кафедра комп''ютерних наук', 'Факультет інформаційних технологій'),
(2, 'Кафедра математики', 'Факультет природничих наук');

-- Groups
INSERT INTO groups (group_id, group_name, speciality, year_of_study, department_id) VALUES
(1, 'КН-21', 'Комп''ютерні науки', 2, 1),
(2, 'КН-22', 'Комп''ютерні науки', 2, 1),
(3, 'МА-21', 'Прикладна математика', 2, 2);

-- Teachers (password is "password123" encoded with BCrypt)
INSERT INTO teachers (teacher_id, first_name, last_name, email, academic_degree, password, department_id) VALUES
(1, 'Олена', 'Сидоренко', 'sidorenko@university.edu', 'Доктор наук', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 1),
(2, 'Петро', 'Коваленко', 'kovalenko@university.edu', 'Кандидат наук', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 1),
(3, 'Марія', 'Шевченко', 'shevchenko@university.edu', 'Професор', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 2);

-- Students (password is "password123" encoded with BCrypt)
INSERT INTO students (student_id, first_name, last_name, email, date_of_birth, enrollment_year, status, password, group_id, created_at) VALUES
(1, 'Іван', 'Петров', 'petrov@student.edu', '2002-05-15', 2020, 'ACTIVE', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 1, CURRENT_TIMESTAMP),
(2, 'Ольга', 'Іваненко', 'ivanenko@student.edu', '2003-08-22', 2021, 'ACTIVE', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 1, CURRENT_TIMESTAMP),
(3, 'Андрій', 'Мельник', 'melnyk@student.edu', '2002-11-10', 2020, 'ACTIVE', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 2, CURRENT_TIMESTAMP),
(4, 'Катерина', 'Бондаренко', 'bondarenko@student.edu', '2003-03-18', 2021, 'ACTIVE', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 3, CURRENT_TIMESTAMP);

-- Courses
INSERT INTO courses (course_id, course_code, course_name, credits, semester, academic_year, is_active) VALUES
(1, 'CS101', 'Вступ до програмування', 5, 1, '2024/2025', true),
(2, 'CS201', 'Структури даних', 6, 2, '2024/2025', true),
(3, 'MA101', 'Математичний аналіз', 5, 1, '2024/2025', true),
(4, 'CS301', 'Бази даних', 5, 1, '2024/2025', true);

-- Course-Teacher assignments
INSERT INTO course_teacher (course_id, teacher_id) VALUES
(1, 1),
(2, 1),
(3, 3),
(4, 2);

-- Enrollments
INSERT INTO enrollments (enrollment_id, student_id, course_id, enrolled_at, status) VALUES
(1, 1, 1, CURRENT_TIMESTAMP, 'COMPLETED'),
(2, 1, 2, CURRENT_TIMESTAMP, 'ACTIVE'),
(3, 2, 1, CURRENT_TIMESTAMP, 'ACTIVE'),
(4, 3, 1, CURRENT_TIMESTAMP, 'COMPLETED'),
(5, 3, 4, CURRENT_TIMESTAMP, 'ACTIVE'),
(6, 4, 3, CURRENT_TIMESTAMP, 'ACTIVE');

-- Grades
INSERT INTO grades (grade_id, student_id, course_id, teacher_id, score, grade_date, comment) VALUES
(1, 1, 1, 1, 90.0, CURRENT_TIMESTAMP, 'Відмінна робота'),
(2, 3, 1, 1, 85.0, CURRENT_TIMESTAMP, 'Дуже добре'),
(3, 2, 1, 1, 75.0, CURRENT_TIMESTAMP, 'Добре');
