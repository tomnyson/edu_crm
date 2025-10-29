ALTER TABLE BRK_CLASS_SCHEDULE_HISTORY
    ADD student_schedule_uuid UUID;

ALTER TABLE BRK_CLASS_SCHEDULE_HISTORY
    ADD CONSTRAINT class_history_student_schedule_fk FOREIGN KEY (student_schedule_uuid) REFERENCES BRK_STUDENT_SCHEDULE (uuid);

-- Update old records, set student schedule to histories --
DO
$$
    DECLARE
        REC record;
    BEGIN
        FOR REC IN (SELECT uuid,
                           class_schedule_uuid,
                           student_uuid,
                           to_char(created_at, 'YYYY-MM-DD HH24:MI') created_time
                    FROM BRK_STUDENT_SCHEDULE)
            LOOP
                UPDATE BRK_CLASS_SCHEDULE_HISTORY
                SET student_schedule_uuid = REC.uuid
                WHERE class_schedule_uuid = REC.class_schedule_uuid
                  AND student_uuid = REC.student_uuid
                  AND to_char(created_at, 'YYYY-MM-DD HH24:MI') = REC.created_time;
            END LOOP;
    END
$$;
;