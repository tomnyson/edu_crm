-- add column roles to student table
ALTER TABLE BRK_STUDENT
    ADD COLUMN roles VARCHAR(50) DEFAULT 'U_STUDENT';

-- add column roles to teacher table
ALTER TABLE BRK_TEACHER
    ADD COLUMN roles VARCHAR(50) DEFAULT 'T_NATIVE';

-- update existing role of user table from PARENT -> U_PARENT
UPDATE BRK_USER
SET roles = 'U_PARENT'
WHERE roles = 'PARENT';