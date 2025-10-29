ALTER TABLE BRK_CLASS_SCHEDULE
    ADD COLUMN teacher_effective_date            DATE,
    ADD COLUMN foreign_teacher_effective_date    DATE,
    ADD COLUMN teaching_assistant_effective_date DATE,
    ADD COLUMN reviewer_effective_date           DATE;