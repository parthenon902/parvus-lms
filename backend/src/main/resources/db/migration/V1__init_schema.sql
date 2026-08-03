-- User Accounts
CREATE TABLE user_accounts (
    user_id SERIAL PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL
);

-- Students
CREATE TABLE students (
    student_id SERIAL PRIMARY KEY,
    user_id INT UNIQUE REFERENCES user_accounts(user_id),
    first_name VARCHAR(255),
    last_name VARCHAR(255),
    phone_number VARCHAR(255)
);

-- Teachers
CREATE TABLE teachers (
    teacher_id SERIAL PRIMARY KEY,
    user_id INT UNIQUE REFERENCES user_accounts(user_id),
    first_name VARCHAR(255),
    last_name VARCHAR(255),
    phone_number VARCHAR(255)
);

-- Courses
CREATE TABLE courses (
    course_id SERIAL PRIMARY KEY,
    teacher_id INT REFERENCES teachers(teacher_id),
    course_name VARCHAR(255) NOT NULL,
    description TEXT
);

-- Course Modules
CREATE TABLE course_modules (
    module_id BIGSERIAL PRIMARY KEY,
    course_id INT NOT NULL REFERENCES courses(course_id),
    title VARCHAR(255) NOT NULL,
    description TEXT,
    order_index INT NOT NULL
);

-- Module Elements (Single Table Inheritance for MaterialElement & AssignmentElement)
CREATE TABLE module_elements (
    module_element_id BIGSERIAL PRIMARY KEY,
    module_id BIGINT REFERENCES course_modules(module_id),
    DTYPE VARCHAR(31),
    title TEXT NOT NULL,
    order_index INT NOT NULL,
    item_type VARCHAR(255),
    content_path TEXT,
    text_body VARCHAR(255),
    max_points INT,
    due_date TIMESTAMP
);

-- Enrollments
CREATE TABLE enrollments (
    enrollment_id SERIAL PRIMARY KEY,
    student_id INT REFERENCES students(student_id),
    course_id INT REFERENCES courses(course_id),
    CONSTRAINT uq_student_course UNIQUE (student_id, course_id)
);

-- Grades
CREATE TABLE grades (
    grade_id SERIAL PRIMARY KEY,
    enrollment_id INT NOT NULL REFERENCES enrollments(enrollment_id),
    value INT,
    date_of_given DATE,
    description VARCHAR(255)
);

-- Submissions
CREATE TABLE submission (
    submission_id BIGSERIAL PRIMARY KEY,
    student_id INT REFERENCES students(student_id),
    assignment_id BIGINT REFERENCES module_elements(module_element_id),
    file_url VARCHAR(255),
    submitted_at TIMESTAMP
);
