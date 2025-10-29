-- add column branch_uuids to student table
ALTER TABLE BRK_STUDENT
    ADD COLUMN branch_uuids VARCHAR(512);

-- add column branch_uuids to teacher table
ALTER TABLE BRK_TEACHER
    ADD COLUMN branch_uuids VARCHAR(512);

-- add column branch_uuids to user table
ALTER TABLE BRK_USER
    ADD COLUMN branch_uuids VARCHAR(512);