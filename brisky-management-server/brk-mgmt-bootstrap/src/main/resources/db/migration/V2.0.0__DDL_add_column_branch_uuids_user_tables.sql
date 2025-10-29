-- add column branch_uuids to student table
ALTER TABLE BRK_STUDENT
    ADD COLUMN branch_uuids VARCHAR(512);
-- migrate data from old column branch_uuid
DO
$$
    DECLARE
        REC record;
    BEGIN
        FOR REC IN (SELECT uuid, branch_uuid FROM BRK_STUDENT)
            LOOP
                UPDATE BRK_STUDENT
                SET branch_uuids = '[' || REC.branch_uuid || ']'
                WHERE uuid = REC.uuid;
            END LOOP;
    END
$$;
;

-- add column branch_uuids to teacher table
ALTER TABLE BRK_TEACHER
    ADD COLUMN branch_uuids VARCHAR(512);
-- migrate data from old column branch_uuid
DO
$$
    DECLARE
        REC record;
    BEGIN
        FOR REC IN (SELECT uuid, branch_uuid FROM BRK_TEACHER)
            LOOP
                UPDATE BRK_TEACHER
                SET branch_uuids = '[' || REC.branch_uuid || ']'
                WHERE uuid = REC.uuid;
            END LOOP;
    END
$$;
;

-- add column branch_uuids to user table
ALTER TABLE BRK_USER
    ADD COLUMN branch_uuids VARCHAR(512);
-- migrate data from old column branch_uuid
DO
$$
    DECLARE
        REC              record;
        BRANCH           record;
        ALL_BRANCH_UUIDS VARCHAR(512) := '';
    BEGIN
        FOR BRANCH IN (SELECT uuid FROM BRK_BRANCH)
            LOOP
                IF ALL_BRANCH_UUIDS <> ''
                THEN
                    ALL_BRANCH_UUIDS := ALL_BRANCH_UUIDS || ',' || BRANCH.uuid;
                ELSE
                    ALL_BRANCH_UUIDS := ALL_BRANCH_UUIDS || BRANCH.uuid;
                END IF;
            END LOOP;
        FOR REC IN (SELECT uuid, branch_uuid FROM BRK_USER)
            LOOP
                UPDATE BRK_USER
                SET branch_uuids = CASE
                                       WHEN branch_uuid IS NOT NULL THEN '[' || REC.branch_uuid || ']'
                                       ELSE '[' || ALL_BRANCH_UUIDS || ']'
                    END
                WHERE uuid = REC.uuid;
            END LOOP;
    END
$$;
;