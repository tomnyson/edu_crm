CREATE TABLE BRK_STORE
(
    uuid            UUID DEFAULT gen_random_uuid() NOT NULL,
    package_uuid    UUID                           NOT NULL,
    stock_quantity  INT,
    updated_by      VARCHAR(512)                   NOT NULL,
    updated_at      TIMESTAMP                      NOT NULL,
    created_by      VARCHAR(512)                   NOT NULL,
    created_at      TIMESTAMP                      NOT NULL,
    PRIMARY KEY (uuid)
);

CREATE TABLE BRK_STORE_HISTORY
(
    uuid                UUID DEFAULT gen_random_uuid() NOT NULL,
    store_uuid          UUID                           NOT NULL,
    branch_uuid         UUID,
    added_date          DATE                           NOT NULL,
    received_user_uuid  UUID,
    added_quantity      INT,
    package_name        VARCHAR(256),
    updated_by          VARCHAR(512)                   NOT NULL,
    updated_at          TIMESTAMP                      NOT NULL,
    created_by          VARCHAR(512)                   NOT NULL,
    created_at          TIMESTAMP                      NOT NULL,
    PRIMARY KEY (uuid)
);

ALTER TABLE BRK_STORE_HISTORY
    ADD CONSTRAINT store_history_store_fk FOREIGN KEY (store_uuid) REFERENCES BRK_STORE (uuid);

DO
$$
    DECLARE
        REC record;
    BEGIN
        FOR REC IN (SELECT uuid FROM BRK_PACKAGE WHERE package_type = 'ITEM')
            LOOP
                INSERT INTO BRK_STORE(package_uuid, updated_by, updated_at, created_by, created_at)
                VALUES (REC.UUID, 'MIGRATION', CURRENT_TIMESTAMP, 'MIGRATION', CURRENT_TIMESTAMP);
            END LOOP;
    END
$$;
;