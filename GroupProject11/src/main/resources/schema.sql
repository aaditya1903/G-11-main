DROP TABLE IF EXISTS student_assessment;
DROP TABLE IF EXISTS assessment;
DROP TABLE IF EXISTS registration;
DROP TABLE IF EXISTS module;
DROP TABLE IF EXISTS course;
DROP TABLE IF EXISTS account;

DROP TYPE IF EXISTS account_type;
CREATE TYPE account_type AS ENUM ('STUDENT', 'PROFESSOR', 'ADMIN');

CREATE TABLE account(
  id SERIAL PRIMARY KEY ,
  account_type account_type,
  first_name VARCHAR(30),
  last_name VARCHAR(30),
  username VARCHAR(30) NOT NULL UNIQUE,
  email VARCHAR(50) NOT NULL UNIQUE,
  password VARCHAR(100) NOT NULL
);

CREATE TABLE course(
  course_name VARCHAR(100) PRIMARY KEY
);

CREATE TABLE module(
  code VARCHAR(10) PRIMARY KEY NOT NULL,
  name VARCHAR(100),
  module_non_condonable BOOLEAN,
  course_name VARCHAR(100),
  module_lead INT,
  FOREIGN KEY (module_lead)
    REFERENCES account (id),
  FOREIGN KEY (course_name)
    REFERENCES course (course_name)
);

CREATE TABLE assessment(
  id SERIAL PRIMARY KEY,
  name VARCHAR(100) NOT NULL,
  weight FLOAT,
  feedback VARCHAR(1250),
  module_code VARCHAR(10),
  FOREIGN KEY (module_code)
    REFERENCES module (code)
);

CREATE TABLE registration(
  id SERIAL PRIMARY KEY,
  student_id INT,
  module_code VARCHAR(10),
  FOREIGN KEY (student_id)
    REFERENCES account (id),
  FOREIGN KEY (module_code)
    REFERENCES module (code)
);

CREATE TABLE student_assessment(
  id SERIAL PRIMARY KEY,
  score FLOAT,
  individual_feedback VARCHAR(1250),
  registration_id INT,
  assessment_id INT,
  FOREIGN KEY (registration_id)
    REFERENCES registration (id),
  FOREIGN KEY (assessment_id)
    REFERENCES assessment (id)
);

INSERT INTO account (account_type, first_name, last_name, username, email, password)
VALUES (
'ADMIN', 'Admin', 'Admin',
'admin', 'admin@example.com', 'password'
);

INSERT INTO account (account_type, first_name, last_name, username, email, password)
VALUES (
'STUDENT', 'student', 'student',
'student', 'student@example.com', 'password'
);

INSERT INTO account (account_type, first_name, last_name, username, email, password)
VALUES (
'PROFESSOR', 'professor', 'professor',
'professor', 'professor@example.com', 'password'
);

INSERT INTO course (course_name)
VALUES ('Computer Science');

INSERT INTO module (code, name, module_non_condonable, course_name, module_lead)
VALUES ('CS101', 'Introduction to Computer Science', FALSE, 'Computer Science', 3);

INSERT INTO registration (student_id, module_code)
VALUES (2, 'CS101');

INSERT INTO assessment (name, weight, feedback, module_code)
VALUES ('Assignment 1', 20, 'Good from the class', 'CS101');

INSERT INTO assessment (name, weight, feedback, module_code)
VALUES ('Assignment 2', 80, 'Alright from the class', 'CS101');

INSERT INTO student_assessment (score, individual_feedback, registration_id, assessment_id)
VALUES (100, 'Good', 1, 1);

INSERT INTO student_assessment (score, individual_feedback, registration_id, assessment_id)
VALUES (70, 'Alright', 1, 2);
