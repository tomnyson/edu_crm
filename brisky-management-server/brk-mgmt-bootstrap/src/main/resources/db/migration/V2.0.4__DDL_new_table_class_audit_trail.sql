CREATE TABLE BRK_CLASS_AUDIT_TRAIL
(
    uuid                  UUID DEFAULT gen_random_uuid() NOT NULL,
    class_uuid            UUID                           NOT NULL,
    object_type           VARCHAR(100)                   NOT NULL,
    object_uuid           UUID,
    object_id             VARCHAR(512),
    entity_reference_uuid UUID,
    entity_reference_name VARCHAR(255),
    from_date             DATE,
    to_date               DATE,
    description           VARCHAR(512),
    updated_by            VARCHAR(512)                   NOT NULL,
    updated_at            TIMESTAMP                      NOT NULL,
    created_by            VARCHAR(512)                   NOT NULL,
    created_at            TIMESTAMP                      NOT NULL,
    PRIMARY KEY (uuid)
);