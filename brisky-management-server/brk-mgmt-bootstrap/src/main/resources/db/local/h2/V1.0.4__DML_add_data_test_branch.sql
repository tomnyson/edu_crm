----- PRIMARY BRANCH!!!! -----
INSERT INTO BRK_BRANCH(uuid, branch_id, branch_name, country_code, zip_code, state, city, address_1, address_2,
                       address_3, updated_by, updated_at, created_by, created_at)
VALUES ('11111111-0000-0000-0000-000000000001'::UUID, 'briskytestcenter', 'Brisky Test Center', 'VN', NULL, 'Vietnam',
        NULL,
        NULL, NULL, NULL, 'MIGRATION', CURRENT_TIMESTAMP, 'MIGRATION', CURRENT_TIMESTAMP);

----- DEFAULT COURSE LIST!!!! -----
INSERT INTO BRK_COURSE (uuid, branch_uuid, course_name, course_type, course_status, updated_by, updated_at, created_by,
                        created_at)
VALUES ('11111111-0000-0000-0000-000000000021'::UUID, '11111111-0000-0000-0000-000000000001'::UUID, 'Khoá Học IELTS',
        'IELTS', 'ACTIVE', 'MIGRATION', CURRENT_TIMESTAMP, 'MIGRATION', CURRENT_TIMESTAMP);
INSERT INTO BRK_COURSE (uuid, branch_uuid, course_name, course_type, course_status, updated_by, updated_at, created_by,
                        created_at)
VALUES ('11111111-0000-0000-0000-000000000022'::UUID, '11111111-0000-0000-0000-000000000001'::UUID, 'Cambridge',
        'CAMBRIDGE', 'ACTIVE', 'MIGRATION', CURRENT_TIMESTAMP, 'MIGRATION', CURRENT_TIMESTAMP);
INSERT INTO BRK_COURSE (uuid, branch_uuid, course_name, course_type, course_status, updated_by, updated_at, created_by,
                        created_at)
VALUES ('11111111-0000-0000-0000-000000000023'::UUID, '11111111-0000-0000-0000-000000000001'::UUID, 'Online',
        'ONLINE', 'ACTIVE', 'MIGRATION', CURRENT_TIMESTAMP, 'MIGRATION', CURRENT_TIMESTAMP);

----- DEFAULT CLASSROOMS!!!! -----
INSERT INTO BRK_CLASSROOM (uuid, branch_uuid, classroom_id, classroom_name, classroom_type, classroom_status,
                           description,
                           updated_by, updated_at,
                           created_by, created_at)
VALUES ('11111111-0000-0000-0000-000000000031'::UUID, '11111111-0000-0000-0000-000000000001'::UUID,
        'briskytestcenter_classroom_840749', 'America (T2-trong)',
        'OFFICE', 'ACTIVE', NULL, 'MIGRATION', CURRENT_TIMESTAMP, 'MIGRATION',
        CURRENT_TIMESTAMP);
INSERT INTO BRK_CLASSROOM (uuid, branch_uuid, classroom_id, classroom_name, classroom_type, classroom_status,
                           description,
                           updated_by, updated_at,
                           created_by, created_at)
VALUES ('11111111-0000-0000-0000-000000000032'::UUID, '11111111-0000-0000-0000-000000000001'::UUID,
        'briskytestcenter_classroom_143489', 'Australia(T3-ngoài)',
        'OFFICE', 'ACTIVE', NULL, 'MIGRATION', CURRENT_TIMESTAMP, 'MIGRATION',
        CURRENT_TIMESTAMP);
INSERT INTO BRK_CLASSROOM (uuid, branch_uuid, classroom_id, classroom_name, classroom_type, classroom_status,
                           description,
                           updated_by, updated_at,
                           created_by, created_at)
VALUES ('11111111-0000-0000-0000-000000000033'::UUID, '11111111-0000-0000-0000-000000000001'::UUID,
        'briskytestcenter_classroom_784735', 'Canada (T3-trong)',
        'OFFICE', 'ACTIVE', NULL, 'MIGRATION', CURRENT_TIMESTAMP, 'MIGRATION',
        CURRENT_TIMESTAMP);
INSERT INTO BRK_CLASSROOM (uuid, branch_uuid, classroom_id, classroom_name, classroom_type, classroom_status,
                           description,
                           updated_by, updated_at,
                           created_by, created_at)
VALUES ('11111111-0000-0000-0000-000000000034'::UUID, '11111111-0000-0000-0000-000000000001'::UUID,
        'briskytestcenter_classroom_503323', 'England (T2-ngoài)',
        'OFFICE', 'ACTIVE', NULL, 'MIGRATION', CURRENT_TIMESTAMP, 'MIGRATION',
        CURRENT_TIMESTAMP);
INSERT INTO BRK_CLASSROOM (uuid, branch_uuid, classroom_id, classroom_name, classroom_type, classroom_status,
                           description,
                           updated_by, updated_at,
                           created_by, created_at)
VALUES ('11111111-0000-0000-0000-000000000035'::UUID, '11111111-0000-0000-0000-000000000001'::UUID,
        'briskytestcenter_classroom_434439', 'London',
        'OFFICE', 'ACTIVE', NULL, 'MIGRATION', CURRENT_TIMESTAMP, 'MIGRATION',
        CURRENT_TIMESTAMP);

----- DEFAULT TEACHERS!!!! -----
INSERT INTO BRK_TEACHER(uuid, branch_uuid, username, display_name, password, first_name, last_name, dob, gender,
                        country_code, mobile, email, address_1, address_2, address_3, status, last_login, retry_times,
                        native_language, fluent_languages, updated_by, updated_at, created_by, created_at,
                        branch_uuids)
VALUES ('11111111-0000-0000-0000-000000000041', '11111111-0000-0000-0000-000000000001', 'teacherA', NULL,
        '$2a$12$ScmJ7qk8X2SM2zF6C0p4ReJql9FS58K/oEYWqq1Drrtk1WIVlTY9u', 'Dương Thị', 'Thanh', NULL, 'FEMALE', 'VN', '-',
        NULL, NULL, NULL, NULL, 'ACTIVE', NULL, 0, NULL, NULL, 'MIGRATION', CURRENT_TIMESTAMP, 'MIGRATION',
        CURRENT_TIMESTAMP, '[11111111-0000-0000-0000-000000000001]');
INSERT INTO BRK_TEACHER(uuid, branch_uuid, username, display_name, password, first_name, last_name, dob, gender,
                        country_code, mobile, email, address_1, address_2, address_3, status, last_login, retry_times,
                        native_language, fluent_languages, updated_by, updated_at, created_by, created_at,
                        branch_uuids)
VALUES ('11111111-0000-0000-0000-000000000042', '11111111-0000-0000-0000-000000000001', 'teacherB', 'Hanna',
        '$2a$12$ScmJ7qk8X2SM2zF6C0p4ReJql9FS58K/oEYWqq1Drrtk1WIVlTY9u', 'Nguyễn Thị Thu', 'Hà', NULL, 'FEMALE', 'VN',
        '-',
        NULL, NULL, NULL, NULL, 'ACTIVE', NULL, 0, NULL, NULL, 'MIGRATION', CURRENT_TIMESTAMP, 'MIGRATION',
        CURRENT_TIMESTAMP, '[11111111-0000-0000-0000-000000000001]');
INSERT INTO BRK_TEACHER(uuid, branch_uuid, username, display_name, password, first_name, last_name, dob, gender,
                        country_code, mobile, email, address_1, address_2, address_3, status, last_login, retry_times,
                        native_language, fluent_languages, updated_by, updated_at, created_by, created_at,
                        branch_uuids)
VALUES ('11111111-0000-0000-0000-000000000043', '11111111-0000-0000-0000-000000000001', 'teacherC', 'Tracy',
        '$2a$12$ScmJ7qk8X2SM2zF6C0p4ReJql9FS58K/oEYWqq1Drrtk1WIVlTY9u', 'Lê Hoàng Diệu', 'Hiền', NULL, 'FEMALE', 'VN',
        '-',
        NULL, NULL, NULL, NULL, 'ACTIVE', NULL, 0, NULL, NULL, 'MIGRATION', CURRENT_TIMESTAMP, 'MIGRATION',
        CURRENT_TIMESTAMP, '[11111111-0000-0000-0000-000000000001]');
INSERT INTO BRK_TEACHER(uuid, branch_uuid, username, display_name, password, first_name, last_name, dob, gender,
                        country_code, mobile, email, address_1, address_2, address_3, status, last_login, retry_times,
                        native_language, fluent_languages, updated_by, updated_at, created_by, created_at,
                        branch_uuids)
VALUES ('11111111-0000-0000-0000-000000000044', '11111111-0000-0000-0000-000000000001', 'teacherD', 'Lana',
        '$2a$12$ScmJ7qk8X2SM2zF6C0p4ReJql9FS58K/oEYWqq1Drrtk1WIVlTY9u', NULL, NULL, NULL, 'FEMALE', 'VN', '-',
        NULL, NULL, NULL, NULL, 'ACTIVE', NULL, 0, NULL, NULL, 'MIGRATION', CURRENT_TIMESTAMP, 'MIGRATION',
        CURRENT_TIMESTAMP, '[11111111-0000-0000-0000-000000000001]');
INSERT INTO BRK_TEACHER(uuid, branch_uuid, username, display_name, password, first_name, last_name, dob, gender,
                        country_code, mobile, email, address_1, address_2, address_3, status, last_login, retry_times,
                        native_language, fluent_languages, updated_by, updated_at, created_by, created_at,
                        branch_uuids)
VALUES ('11111111-0000-0000-0000-000000000045', '11111111-0000-0000-0000-000000000001', 'teacherE', 'Anna',
        '$2a$12$ScmJ7qk8X2SM2zF6C0p4ReJql9FS58K/oEYWqq1Drrtk1WIVlTY9u', 'Đinh Thị', ' Ngoan', NULL, 'FEMALE', 'VN', '-',
        NULL, NULL, NULL, NULL, 'ACTIVE', NULL, 0, NULL, NULL, 'MIGRATION', CURRENT_TIMESTAMP, 'MIGRATION',
        CURRENT_TIMESTAMP, '[11111111-0000-0000-0000-000000000001]');