USE certification_db;

CREATE TABLE enterprises (
  id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(100) NOT NULL,
  type ENUM('SCHOOL','INSTITUTE') NOT NULL
);

CREATE TABLE users (
  id INT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(50) UNIQUE NOT NULL,
  password VARCHAR(100) NOT NULL,
  full_name VARCHAR(100) NOT NULL,
  email VARCHAR(100),
  role ENUM('STUDENT','SCHOOL_ADMIN','INSTRUCTOR','INSTITUTE_ADMIN') NOT NULL,
  enterprise_id INT NOT NULL,
  FOREIGN KEY (enterprise_id) REFERENCES enterprises(id)
);

CREATE TABLE courses (
  id INT AUTO_INCREMENT PRIMARY KEY,
  title VARCHAR(150) NOT NULL,
  description TEXT,
  credits INT DEFAULT 3,
  enterprise_id INT NOT NULL,
  FOREIGN KEY (enterprise_id) REFERENCES enterprises(id)
);

CREATE TABLE work_requests (
  id INT AUTO_INCREMENT PRIMARY KEY,
  request_type VARCHAR(50) NOT NULL,
  sender_id INT NOT NULL,
  receiver_id INT,
  course_id INT,
  status ENUM('PENDING','APPROVED','REJECTED','COMPLETED') DEFAULT 'PENDING',
  message VARCHAR(500),
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (sender_id) REFERENCES users(id),
  FOREIGN KEY (receiver_id) REFERENCES users(id),
  FOREIGN KEY (course_id) REFERENCES courses(id)
);

CREATE TABLE certificates (
  id INT AUTO_INCREMENT PRIMARY KEY,
  student_id INT NOT NULL,
  course_id INT NOT NULL,
  issued_by INT NOT NULL,
  issue_date DATE NOT NULL,
  FOREIGN KEY (student_id) REFERENCES users(id),
  FOREIGN KEY (course_id) REFERENCES courses(id),
  FOREIGN KEY (issued_by) REFERENCES users(id)
);
