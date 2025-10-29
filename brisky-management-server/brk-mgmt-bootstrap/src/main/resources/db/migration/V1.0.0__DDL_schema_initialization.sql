CREATE TABLE BRK_BRANCH
(
    uuid         UUID DEFAULT gen_random_uuid() NOT NULL,
    branch_id    VARCHAR(20) UNIQUE             NOT NULL,
    branch_name  VARCHAR(100)                   NOT NULL,
    country_code VARCHAR(2)                     NOT NULL,
    zip_code     INT,
    state        VARCHAR(50),
    city         VARCHAR(50),
    address_1    VARCHAR(50),
    address_2    VARCHAR(50),
    address_3    VARCHAR(50),
    updated_by   VARCHAR(512)                   NOT NULL,
    updated_at   TIMESTAMP                      NOT NULL,
    created_by   VARCHAR(512)                   NOT NULL,
    created_at   TIMESTAMP                      NOT NULL,
    PRIMARY KEY (uuid)
);

CREATE TABLE BRK_USER
(
    uuid         UUID DEFAULT gen_random_uuid() NOT NULL,
    branch_uuid  UUID,
    username     VARCHAR(25)                    NOT NULL,
    display_name VARCHAR(100),
    password     VARCHAR(100),
    first_name   VARCHAR(50),
    last_name    VARCHAR(50),
    dob          DATE,
    gender       VARCHAR(7),
    country_code VARCHAR(2),
    country      VARCHAR(50),
    mobile       VARCHAR(20)                    NOT NULL,
    email        VARCHAR(50),
    address_1    VARCHAR(50),
    address_2    VARCHAR(50),
    address_3    VARCHAR(50),
    status       VARCHAR(50)                    NOT NULL,
    last_login   TIMESTAMP,
    retry_times  INT,
    roles        VARCHAR(50),
    updated_by   VARCHAR(512)                   NOT NULL,
    updated_at   TIMESTAMP                      NOT NULL,
    created_by   VARCHAR(512)                   NOT NULL,
    created_at   TIMESTAMP                      NOT NULL,
    PRIMARY KEY (uuid)
);

CREATE TABLE BRK_TEACHER
(
    uuid             UUID DEFAULT gen_random_uuid() NOT NULL,
    branch_uuid      UUID                           NOT NULL,
    username         VARCHAR(25)                    NOT NULL,
    display_name     VARCHAR(100),
    password         VARCHAR(100),
    first_name       VARCHAR(50),
    last_name        VARCHAR(50),
    dob              DATE,
    gender           VARCHAR(7),
    country_code     VARCHAR(2),
    country          VARCHAR(50),
    mobile           VARCHAR(20)                    NOT NULL,
    email            VARCHAR(50),
    address_1        VARCHAR(50),
    address_2        VARCHAR(50),
    address_3        VARCHAR(50),
    status           VARCHAR(50)                    NOT NULL,
    last_login       TIMESTAMP,
    retry_times      INT,
    native_language  VARCHAR(50),
    fluent_languages VARCHAR(200),
    updated_by       VARCHAR(512)                   NOT NULL,
    updated_at       TIMESTAMP                      NOT NULL,
    created_by       VARCHAR(512)                   NOT NULL,
    created_at       TIMESTAMP                      NOT NULL,
    PRIMARY KEY (uuid)
);

CREATE TABLE BRK_STUDENT
(
    uuid                 UUID DEFAULT gen_random_uuid() NOT NULL,
    branch_uuid          UUID                           NOT NULL,
    parent_uuid          UUID,
    username             VARCHAR(25)                    NOT NULL,
    display_name         VARCHAR(100),
    password             VARCHAR(100),
    first_name           VARCHAR(50),
    last_name            VARCHAR(50),
    dob                  DATE,
    gender               VARCHAR(7),
    country_code         VARCHAR(2),
    country              VARCHAR(50),
    mobile               VARCHAR(20)                    NOT NULL,
    email                VARCHAR(50),
    address_1            VARCHAR(50),
    address_2            VARCHAR(50),
    address_3            VARCHAR(50),
    status               VARCHAR(50)                    NOT NULL,
    last_login           TIMESTAMP,
    retry_times          INT,
    status_updated_at    TIMESTAMP                      NOT NULL,
    completed_classes    INT,
    registered_classes   INT,
    entrance_test_result VARCHAR(256),
    referral_source      VARCHAR(50),
    note                 VARCHAR(256),
    updated_by           VARCHAR(512)                   NOT NULL,
    updated_at           TIMESTAMP                      NOT NULL,
    created_by           VARCHAR(512)                   NOT NULL,
    created_at           TIMESTAMP                      NOT NULL,
    PRIMARY KEY (uuid)
);

CREATE TABLE BRK_COURSE
(
    uuid          UUID DEFAULT gen_random_uuid() NOT NULL,
    branch_uuid   UUID                           NOT NULL,
    course_name   VARCHAR(100)                   NOT NULL,
    course_type   VARCHAR(50)                    NOT NULL,
    course_status VARCHAR(50)                    NOT NULL,
    updated_by    VARCHAR(512)                   NOT NULL,
    updated_at    TIMESTAMP                      NOT NULL,
    created_by    VARCHAR(512)                   NOT NULL,
    created_at    TIMESTAMP                      NOT NULL,
    PRIMARY KEY (uuid)
);

CREATE TABLE BRK_CLASS
(
    uuid         UUID DEFAULT gen_random_uuid() NOT NULL,
    branch_uuid  UUID                           NOT NULL,
    course_uuid  UUID                           NOT NULL,
    class_id     VARCHAR(100) UNIQUE            NOT NULL,
    class_name   VARCHAR(100)                   NOT NULL,
    class_type   VARCHAR(50)                    NOT NULL,
    start_date   DATE                           NOT NULL,
    end_date     DATE,
    class_status VARCHAR(50)                    NOT NULL,
    updated_by   VARCHAR(512)                   NOT NULL,
    updated_at   TIMESTAMP                      NOT NULL,
    created_by   VARCHAR(512)                   NOT NULL,
    created_at   TIMESTAMP                      NOT NULL,
    PRIMARY KEY (uuid)
);

CREATE TABLE BRK_CLASSROOM
(
    uuid             UUID DEFAULT gen_random_uuid() NOT NULL,
    branch_uuid      UUID                           NOT NULL,
    classroom_id     VARCHAR(100) UNIQUE            NOT NULL,
    classroom_name   VARCHAR(100)                   NOT NULL,
    classroom_type   VARCHAR(50),
    classroom_status VARCHAR(50)                    NOT NULL,
    description      VARCHAR(255),
    updated_by       VARCHAR(512)                   NOT NULL,
    updated_at       TIMESTAMP                      NOT NULL,
    created_by       VARCHAR(512)                   NOT NULL,
    created_at       TIMESTAMP                      NOT NULL,
    PRIMARY KEY (uuid)
);

CREATE TABLE BRK_CLASS_SCHEDULE
(
    uuid              UUID DEFAULT gen_random_uuid() NOT NULL,
    class_uuid        UUID                           NOT NULL,
    classroom_uuid    UUID                           NOT NULL,
    teacher_uuid      UUID                           NOT NULL,
    time_slot         VARCHAR(50)                    NOT NULL,
    week_day          INT                            NOT NULL,
    start_date        DATE                           NOT NULL,
    end_date          DATE,
    learning_quantity INT  DEFAULT 0,
    trial_quantity    INT  DEFAULT 0,
    in_debt_quantity  INT  DEFAULT 0,
    loa_quantity      INT  DEFAULT 0,
    skip_quantity     INT  DEFAULT 0,
    status            VARCHAR(50),
    description       VARCHAR(255),
    updated_by        VARCHAR(512)                   NOT NULL,
    updated_at        TIMESTAMP                      NOT NULL,
    created_by        VARCHAR(512)                   NOT NULL,
    created_at        TIMESTAMP                      NOT NULL,
    PRIMARY KEY (uuid)
);

CREATE TABLE BRK_STUDENT_SCHEDULE
(
    uuid                    UUID DEFAULT gen_random_uuid() NOT NULL,
    classroom_uuid          UUID                           NOT NULL,
    teacher_uuid            UUID                           NOT NULL,
    time_slot               VARCHAR(50)                    NOT NULL,
    week_day                INT                            NOT NULL,
    student_uuid            UUID                           NOT NULL,
    class_schedule_uuid     UUID                           NOT NULL,
    student_schedule_status VARCHAR(50)                    NOT NULL,
    registered_quantity     INT  DEFAULT 0,
    completed_quantity      INT  DEFAULT 0,
    loa_quantity            INT  DEFAULT 0,
    transfer_quantity       INT  DEFAULT 0,
    start_date              DATE                           NOT NULL,
    end_date                DATE,
    loa_effective_date      DATE,
    description             VARCHAR(255),
    updated_by              VARCHAR(512)                   NOT NULL,
    updated_at              TIMESTAMP                      NOT NULL,
    created_by              VARCHAR(512)                   NOT NULL,
    created_at              TIMESTAMP                      NOT NULL,
    PRIMARY KEY (uuid)
);

CREATE TABLE BRK_STUDENT_CLASS_HISTORY
(
    uuid            UUID DEFAULT gen_random_uuid() NOT NULL,
    class_uuid      UUID                           NOT NULL,
    student_uuid    UUID                           NOT NULL,
    reference_uuid  UUID,
    update_quantity INT  DEFAULT 0,
    update_type     VARCHAR(50)                    NOT NULL,
    start_date      DATE,
    end_date        DATE,
    note            VARCHAR(255),
    updated_by      VARCHAR(512)                   NOT NULL,
    updated_at      TIMESTAMP                      NOT NULL,
    created_by      VARCHAR(512)                   NOT NULL,
    created_at      TIMESTAMP                      NOT NULL,
    PRIMARY KEY (uuid)
);


CREATE TABLE BRK_CLASS_SCHEDULE_HISTORY
(
    uuid                UUID DEFAULT gen_random_uuid() NOT NULL,
    class_schedule_uuid UUID                           NOT NULL,
    student_uuid        UUID                           NOT NULL,
    makeup_teacher_uuid UUID,
    schedule_date       DATE                           NOT NULL,
    absence_date        DATE,
    makeup_date         DATE,
    history_status      VARCHAR(50),
    description         VARCHAR(255),
    updated_by          VARCHAR(512)                   NOT NULL,
    updated_at          TIMESTAMP                      NOT NULL,
    created_by          VARCHAR(512)                   NOT NULL,
    created_at          TIMESTAMP                      NOT NULL,
    PRIMARY KEY (uuid)
);

CREATE TABLE BRK_HOLIDAY
(
    uuid              UUID DEFAULT gen_random_uuid() NOT NULL,
    name              VARCHAR(255)                   NOT NULL,
    start_date        DATE                           NOT NULL,
    end_date          DATE,
    notification      VARCHAR(255),
    excluded_schedule VARCHAR(512),
    status            VARCHAR(50),
    description       VARCHAR(255),
    updated_by        VARCHAR(512)                   NOT NULL,
    updated_at        TIMESTAMP                      NOT NULL,
    created_by        VARCHAR(512)                   NOT NULL,
    created_at        TIMESTAMP                      NOT NULL,
    PRIMARY KEY (uuid)
);