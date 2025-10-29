-- FKs --
ALTER TABLE BRK_TEACHER
    ADD CONSTRAINT teacher_branch_fk FOREIGN KEY (branch_uuid) REFERENCES BRK_BRANCH (uuid);

ALTER TABLE BRK_STUDENT
    ADD CONSTRAINT student_branch_fk FOREIGN KEY (branch_uuid) REFERENCES BRK_BRANCH (uuid);

ALTER TABLE BRK_COURSE
    ADD CONSTRAINT course_branch_fk FOREIGN KEY (branch_uuid) REFERENCES BRK_BRANCH (uuid);

ALTER TABLE BRK_CLASS
    ADD CONSTRAINT class_branch_fk FOREIGN KEY (branch_uuid) REFERENCES BRK_BRANCH (uuid),
    ADD CONSTRAINT class_COURSE_fk FOREIGN KEY (course_uuid) REFERENCES BRK_COURSE (uuid);

ALTER TABLE BRK_CLASSROOM
    ADD CONSTRAINT classroom_branch_fk FOREIGN KEY (branch_uuid) REFERENCES BRK_BRANCH (uuid);

ALTER TABLE BRK_CLASS_SCHEDULE
    ADD CONSTRAINT class_schedule_class_fk FOREIGN KEY (class_uuid) REFERENCES BRK_CLASS (uuid),
    ADD CONSTRAINT class_schedule_classroom_fk FOREIGN KEY (classroom_uuid) REFERENCES BRK_CLASSROOM (uuid),
    ADD CONSTRAINT class_schedule_teacher_fk FOREIGN KEY (teacher_uuid) REFERENCES BRK_TEACHER (uuid);

ALTER TABLE BRK_STUDENT_SCHEDULE
    ADD CONSTRAINT student_schedule_class_schedule_fk FOREIGN KEY (class_schedule_uuid) REFERENCES BRK_CLASS_SCHEDULE (uuid),
    ADD CONSTRAINT student_schedule_classroom_fk FOREIGN KEY (classroom_uuid) REFERENCES BRK_CLASSROOM (uuid),
    ADD CONSTRAINT student_schedule_teacher_fk FOREIGN KEY (teacher_uuid) REFERENCES BRK_TEACHER (uuid),
    ADD CONSTRAINT student_schedule_student_fk FOREIGN KEY (student_uuid) REFERENCES BRK_STUDENT (uuid);

ALTER TABLE BRK_STUDENT_CLASS_HISTORY
    ADD CONSTRAINT student_class_class_fk FOREIGN KEY (class_uuid) REFERENCES BRK_CLASS (uuid),
    ADD CONSTRAINT student_class_student_fk FOREIGN KEY (student_uuid) REFERENCES BRK_STUDENT (uuid);

ALTER TABLE BRK_CLASS_SCHEDULE_HISTORY
    ADD CONSTRAINT class_history_class_schedule_fk FOREIGN KEY (class_schedule_uuid) REFERENCES BRK_CLASS_SCHEDULE (uuid),
    ADD CONSTRAINT class_history_student_fk FOREIGN KEY (student_uuid) REFERENCES BRK_STUDENT (uuid);

ALTER TABLE BRK_INVOICE
    ADD CONSTRAINT invoice_branch_fk FOREIGN KEY (branch_uuid) REFERENCES BRK_BRANCH (uuid),
    ADD CONSTRAINT invoice_student_fk FOREIGN KEY (student_uuid) REFERENCES BRK_STUDENT (uuid);

ALTER TABLE BRK_ORDER
    ADD CONSTRAINT order_invoice_fk FOREIGN KEY (invoice_uuid) REFERENCES BRK_INVOICE (uuid);