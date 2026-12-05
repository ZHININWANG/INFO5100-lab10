USE certification_db;

INSERT INTO enterprises (name, type) VALUES
 ('Northeastern University', 'SCHOOL'),
 ('TechSkills Institute', 'INSTITUTE');

INSERT INTO users (username, password, full_name, email, role, enterprise_id) VALUES
 ('student1', '123', 'Alice Student', 'alice@school.edu', 'STUDENT', 1),
 ('schooladmin', '123', 'Bob SchoolAdmin', 'bob@school.edu', 'SCHOOL_ADMIN', 1),
 ('instructor1', '123', 'Carol Instructor', 'carol@tech.com', 'INSTRUCTOR', 2),
 ('instadmin', '123', 'Dave InstituteAdmin', 'dave@tech.com', 'INSTITUTE_ADMIN', 2);

INSERT INTO courses (title, description, credits, enterprise_id) VALUES
 ('Java Programming Cert', 'Industry Java certification', 3, 2),
 ('Data Analysis Cert', 'Python and SQL analytics', 3, 2);
