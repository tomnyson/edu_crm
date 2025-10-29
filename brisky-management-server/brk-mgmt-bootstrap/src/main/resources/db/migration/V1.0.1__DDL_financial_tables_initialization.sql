CREATE TABLE BRK_PACKAGE
(
    uuid         UUID DEFAULT gen_random_uuid() NOT NULL,
    package_name VARCHAR(256) UNIQUE            NOT NULL,
    package_type VARCHAR(50)                    NOT NULL,
    single_price NUMERIC(16, 2)                 NOT NULL,
    status       VARCHAR(50)                    NOT NULL,
    quantity     INT                            NOT NULL,
    currency     VARCHAR(3),
    updated_by   VARCHAR(512)                   NOT NULL,
    updated_at   TIMESTAMP                      NOT NULL,
    created_by   VARCHAR(512)                   NOT NULL,
    created_at   TIMESTAMP                      NOT NULL,
    PRIMARY KEY (uuid)
);

CREATE TABLE BRK_INVOICE
(
    uuid                UUID DEFAULT gen_random_uuid() NOT NULL,
    invoice_id          VARCHAR(256) UNIQUE            NOT NULL,
    branch_uuid         UUID                           NOT NULL,
    src_parent_uuid     UUID,
    student_uuid        UUID                           NOT NULL,
    origin_payment_uuid UUID,
    contract_type       VARCHAR(50),
    payment_method      VARCHAR(50),
    payment_type        VARCHAR(50),
    invoice_status      VARCHAR(50)                    NOT NULL,
    currency            VARCHAR(3),
    total_amount        NUMERIC(16, 2)                 NOT NULL,
    discount_amount     NUMERIC(16, 2),
    paid_amount         NUMERIC(16, 2),
    paid_date           DATE,
    creation_date       DATE                           NOT NULL,
    creator_uuid        UUID,
    completed_date      DATE,
    updated_by          VARCHAR(512)                   NOT NULL,
    updated_at          TIMESTAMP                      NOT NULL,
    created_by          VARCHAR(512)                   NOT NULL,
    created_at          TIMESTAMP                      NOT NULL,
    PRIMARY KEY (uuid)
);

CREATE TABLE BRK_ORDER
(
    uuid            UUID DEFAULT gen_random_uuid() NOT NULL,
    invoice_uuid    UUID                           NOT NULL,
    package_uuid    UUID,
    class_uuid      UUID,
    discount_amount NUMERIC(16, 2),
    status          VARCHAR(50),
    updated_by      VARCHAR(512)                   NOT NULL,
    updated_at      TIMESTAMP                      NOT NULL,
    created_by      VARCHAR(512)                   NOT NULL,
    created_at      TIMESTAMP                      NOT NULL,
    PRIMARY KEY (uuid)
);