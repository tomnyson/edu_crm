CREATE TABLE BRK_INSTALLMENT
(
    uuid          UUID DEFAULT gen_random_uuid() NOT NULL,
    invoice_uuid  UUID                           NOT NULL,
    paid_amount   NUMERIC(16, 2),
    ordinal       INT,
    status        VARCHAR(50),
    creation_date DATE,
    note          VARCHAR(255),
    updated_by    VARCHAR(512)                   NOT NULL,
    updated_at    TIMESTAMP                      NOT NULL,
    created_by    VARCHAR(512)                   NOT NULL,
    created_at    TIMESTAMP                      NOT NULL,
    PRIMARY KEY (uuid)
);
ALTER TABLE BRK_INSTALLMENT
    ADD CONSTRAINT installment_invoice_fk FOREIGN KEY (invoice_uuid) REFERENCES BRK_INVOICE (uuid);