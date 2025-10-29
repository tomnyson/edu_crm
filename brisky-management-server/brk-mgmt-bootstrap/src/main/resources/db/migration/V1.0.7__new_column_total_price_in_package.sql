ALTER TABLE BRK_PACKAGE
    ADD total_price NUMERIC(16, 2);

ALTER TABLE BRK_PACKAGE
    ALTER COLUMN single_price DROP NOT NULL;

DO
$$
    DECLARE
        REC record;
    BEGIN
        FOR REC IN (SELECT uuid, single_price, quantity FROM BRK_PACKAGE)
            LOOP
                UPDATE BRK_PACKAGE
                SET total_price = REC.single_price * REC.quantity
                WHERE uuid = REC.uuid;
            END LOOP;
    END
$$;
;