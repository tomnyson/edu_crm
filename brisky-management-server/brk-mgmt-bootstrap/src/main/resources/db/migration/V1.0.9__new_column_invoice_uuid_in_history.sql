ALTER TABLE BRK_STUDENT_CLASS_HISTORY
    ADD invoice_uuid UUID;

-- Update old records, set invoice_uuid --
DO
$$
    DECLARE
        REC record;
    BEGIN
        FOR REC IN (SELECT uuid, student_uuid FROM BRK_INVOICE
                                -- ignore test data, will be handle manually --
                                WHERE branch_uuid <> '11111111-0000-0000-0000-000000000001')
            LOOP
                UPDATE BRK_STUDENT_CLASS_HISTORY
                SET invoice_uuid = REC.uuid
                WHERE student_uuid = REC.student_uuid;
            END LOOP;
    END
$$;
;