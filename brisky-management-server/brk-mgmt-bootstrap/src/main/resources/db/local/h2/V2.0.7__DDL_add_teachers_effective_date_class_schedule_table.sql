ALTER TABLE BRK_CLASS_SCHEDULE
    ADD COLUMN teacher_effective_date DATE;
ALTER TABLE BRK_CLASS_SCHEDULE
    ADD COLUMN foreign_teacher_effective_date DATE;
ALTER TABLE BRK_CLASS_SCHEDULE
    ADD COLUMN teaching_assistant_effective_date DATE;
ALTER TABLE BRK_CLASS_SCHEDULE
    ADD COLUMN reviewer_effective_date DATE;