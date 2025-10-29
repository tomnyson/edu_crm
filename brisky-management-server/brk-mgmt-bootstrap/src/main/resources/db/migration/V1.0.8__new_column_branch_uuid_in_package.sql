ALTER TABLE BRK_PACKAGE
    ADD branch_uuid UUID;

DO
$$
    DECLARE
        REC record;
        UNIQUE_CONSTRAINT_NAME VARCHAR(255);
    BEGIN
        -- select the unique constraint key
        SELECT conname
        into UNIQUE_CONSTRAINT_NAME
        FROM pg_constraint
        WHERE conrelid = 'BRK_PACKAGE'::regclass
          AND contype = 'u';
        EXECUTE format('ALTER TABLE BRK_PACKAGE DROP CONSTRAINT %s', UNIQUE_CONSTRAINT_NAME);

        -- all are test data till now, therefore set branch_uuid to test branch
        FOR REC IN (SELECT uuid, single_price, quantity FROM BRK_PACKAGE)
            LOOP
                UPDATE BRK_PACKAGE
                SET branch_uuid = '11111111-0000-0000-0000-000000000001'
                WHERE uuid = REC.uuid;
            END LOOP;
    END
$$;
;

ALTER TABLE BRK_PACKAGE
    ALTER COLUMN branch_uuid SET NOT NULL;

ALTER TABLE BRK_PACKAGE
    ADD CONSTRAINT package_branch_fk FOREIGN KEY (branch_uuid) REFERENCES BRK_BRANCH (uuid);