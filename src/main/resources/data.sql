-- Демонстраційні дані (ідемпотентно для PostgreSQL — ON CONFLICT DO NOTHING)

-- Викладачі
INSERT INTO teachers (id, first_name, last_name, email, date_of_birth, position) VALUES
    (1, 'Олег',   'Коваленко', 'oleg@uni.edu',  '1980-05-15', 'PROFESSOR'),
    (2, 'Анна',   'Шевченко',  'anna@uni.edu',  '1985-08-20', 'ASSOCIATE_PROFESSOR'),
    (3, 'Ігор',   'Бондар',    'igor@uni.edu',  '1975-03-10', 'ASSISTANT')
ON CONFLICT (id) DO NOTHING;

-- Студенти
INSERT INTO students (id, first_name, last_name, email, enrollment_year, status) VALUES
    (1, 'Марія', 'Петренко', 'maria@uni.edu',   2023, 'ACTIVE'),
    (2, 'Дмитро','Іваненко',  'dmytro@uni.edu', 2023, 'ACTIVE'),
    (3, 'Софія', 'Кравчук',   'sofia@uni.edu',  2024, 'ACTIVE'),
    (4, 'Андрій','Мельник',   'andriy@uni.edu', 2022, 'GRADUATED'),
    (5, 'Олена', 'Ткаченко',  'olena@uni.edu',  2024, 'ACADEMIC_LEAVE')
ON CONFLICT (id) DO NOTHING;

-- Курси
INSERT INTO courses (id, name, credits, description, teacher_id) VALUES
    (1, 'Mathematics',   4, 'Higher mathematics and calculus',          1),
    (2, 'Physics',       5, 'General physics',                          1),
    (3, 'Databases',     3, 'Relational databases and SQL',             2),
    (4, 'Algorithms',    4, 'Data structures and algorithms',           2),
    (5, 'English',       2, 'Academic English',                         3)
ON CONFLICT (id) DO NOTHING;

-- Зарахування
INSERT INTO enrollments (id, student_id, course_id, semester, enrollment_year, paid, grade) VALUES
    (1, 1, 1, 1, 2023, TRUE,  'A'),
    (2, 1, 3, 1, 2023, TRUE,  'B'),
    (3, 1, 2, 2, 2023, FALSE, NULL),
    (4, 2, 1, 1, 2023, TRUE,  'B'),
    (5, 2, 4, 2, 2023, FALSE, NULL),
    (6, 3, 3, 1, 2024, TRUE,  'A'),
    (7, 3, 5, 1, 2024, TRUE,  'C'),
    (8, 4, 1, 1, 2022, TRUE,  'A'),
    (9, 4, 2, 1, 2022, TRUE,  'A'),
    (10,4, 4, 2, 2022, TRUE,  'B')
ON CONFLICT (id) DO NOTHING;

-- Відновити лічильники auto-increment після вставок з явними id
-- (інакше нові записи отримували б id=1 і конфліктували з demo-даними)
SELECT setval(pg_get_serial_sequence('students','id'),    GREATEST((SELECT MAX(id) FROM students),1));
SELECT setval(pg_get_serial_sequence('teachers','id'),    GREATEST((SELECT MAX(id) FROM teachers),1));
SELECT setval(pg_get_serial_sequence('courses','id'),     GREATEST((SELECT MAX(id) FROM courses),1));
SELECT setval(pg_get_serial_sequence('enrollments','id'), GREATEST((SELECT MAX(id) FROM enrollments),1));

