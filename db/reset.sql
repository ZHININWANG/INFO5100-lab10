USE certification_db;

SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE certificates;
TRUNCATE TABLE work_requests;
SET FOREIGN_KEY_CHECKS = 1;

DELETE FROM courses WHERE id > 2;
ALTER TABLE courses AUTO_INCREMENT = 3;
UPDATE courses SET title='Java Programming Cert', description='Industry Java certification', credits=3 WHERE id=1;
UPDATE courses SET title='Data Analysis Cert', description='Python and SQL analytics', credits=3 WHERE id=2;
