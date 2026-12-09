USE certification_db;

ALTER TABLE work_requests
  ADD COLUMN student_id INT NULL,
  ADD FOREIGN KEY (student_id) REFERENCES users(id);

UPDATE work_requests SET student_id = sender_id
 WHERE request_type = 'CERTIFICATION_APPLICATION';
