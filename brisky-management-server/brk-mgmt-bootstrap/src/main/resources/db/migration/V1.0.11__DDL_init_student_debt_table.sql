CREATE TABLE BRK_STUDENT_DEBT
(
    uuid                  UUID DEFAULT gen_random_uuid() NOT NULL,
    branch_uuid           UUID                           NOT NULL,
    student_uuid          UUID                           NOT NULL,
    class_uuid            UUID                           NOT NULL,
    student_schedule_uuid UUID,
    invoice_uuid          UUID,
    debt_dates            VARCHAR(512),
    debt_type             VARCHAR(50)                    NOT NULL,
    status                VARCHAR(50)                    NOT NULL,
    note                  VARCHAR(512),
    updated_by            VARCHAR(512)                   NOT NULL,
    updated_at            TIMESTAMP                      NOT NULL,
    created_by            VARCHAR(512)                   NOT NULL,
    created_at            TIMESTAMP                      NOT NULL,
    PRIMARY KEY (uuid)
);