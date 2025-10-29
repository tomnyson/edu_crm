ALTER TABLE BRK_CLASS_SCHEDULE
    ADD COLUMN teacher_time_slot            VARCHAR(50),
    ADD COLUMN foreign_teacher_uuid         UUID,
    ADD COLUMN foreign_teacher_time_slot    VARCHAR(50),
    ADD COLUMN teaching_assistant_uuid      UUID,
    ADD COLUMN teaching_assistant_time_slot VARCHAR(50),
    ADD COLUMN reviewer_uuid                UUID;