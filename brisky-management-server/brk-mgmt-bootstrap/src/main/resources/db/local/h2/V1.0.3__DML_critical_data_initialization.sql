----- PRIMARY BRANCH!!!! -----
INSERT INTO BRK_BRANCH(uuid, branch_id, branch_name, country_code, zip_code, state, city, address_1, address_2,
                       address_3, updated_by, updated_at, created_by, created_at)
VALUES ('00000000-0000-0000-0000-000000000001'::UUID, 'briskytm', 'Brisky Tây Mỗ', 'VN', NULL, 'Vietnam', NULL,
        NULL, NULL, NULL, 'MIGRATION', CURRENT_TIMESTAMP, 'MIGRATION', CURRENT_TIMESTAMP);
INSERT INTO BRK_BRANCH(uuid, branch_id, branch_name, country_code, zip_code, state, city, address_1, address_2,
                       address_3, updated_by, updated_at, created_by, created_at)
VALUES ('00000000-0000-0000-0000-000000000002'::UUID, 'briskyttd', 'Brisky Tân Tây Đô', 'VN', NULL, 'Vietnam', NULL,
        NULL, NULL, NULL, 'MIGRATION', CURRENT_TIMESTAMP, 'MIGRATION', CURRENT_TIMESTAMP);

----- PRIMARY ADMIN USER!!!! -----
INSERT INTO BRK_USER (uuid, branch_uuid, username, display_name, password, first_name, last_name, dob, gender,
                      country_code, mobile, email, address_1, address_2, address_3, status, last_login, retry_times,
                      roles, updated_by, updated_at, created_by, created_at, branch_uuids)
VALUES ('00000000-0000-0000-0000-000000000011'::UUID, NULL, 'testadmin', 'test_admin',
        '$2a$04$LtwoRxlqCkGJEKdZAWx5/.AJJPdmyrICnjDBVPc.Jp644FkD6Ey0a', 'Test', 'Administrator', NULL, 'UNKNOWN',
        'VN', '01234567890', 'testadmin@brisky.com', NULL, NULL, NULL, 'ACTIVE', NULL, 0, 'ADMINISTRATOR', 'MIGRATION',
        CURRENT_TIMESTAMP, 'MIGRATION', CURRENT_TIMESTAMP,
        '[00000000-0000-0000-0000-000000000001,00000000-0000-0000-0000-000000000002,11111111-0000-0000-0000-000000000001]');

----- DEFAULT COURSE LIST!!!! -----
INSERT INTO BRK_COURSE (uuid, branch_uuid, course_name, course_type, course_status, updated_by, updated_at, created_by,
                        created_at)
VALUES ('00000000-0000-0000-0000-000000000021'::UUID, '00000000-0000-0000-0000-000000000001'::UUID, 'Khoá Học IELTS',
        'IELTS', 'ACTIVE', 'MIGRATION', CURRENT_TIMESTAMP, 'MIGRATION', CURRENT_TIMESTAMP);
INSERT INTO BRK_COURSE (uuid, branch_uuid, course_name, course_type, course_status, updated_by, updated_at, created_by,
                        created_at)
VALUES ('00000000-0000-0000-0000-000000000022'::UUID, '00000000-0000-0000-0000-000000000001'::UUID, 'Cambridge',
        'CAMBRIDGE', 'ACTIVE', 'MIGRATION', CURRENT_TIMESTAMP, 'MIGRATION', CURRENT_TIMESTAMP);
INSERT INTO BRK_COURSE (uuid, branch_uuid, course_name, course_type, course_status, updated_by, updated_at, created_by,
                        created_at)
VALUES ('00000000-0000-0000-0000-000000000023'::UUID, '00000000-0000-0000-0000-000000000001'::UUID, 'Online',
        'ONLINE', 'ACTIVE', 'MIGRATION', CURRENT_TIMESTAMP, 'MIGRATION', CURRENT_TIMESTAMP);
INSERT INTO BRK_COURSE (uuid, branch_uuid, course_name, course_type, course_status, updated_by, updated_at, created_by,
                        created_at)
VALUES ('00000000-0000-0000-0000-000000000024'::UUID, '00000000-0000-0000-0000-000000000002'::UUID, 'Khoá Học IELTS',
        'IELTS', 'ACTIVE', 'MIGRATION', CURRENT_TIMESTAMP, 'MIGRATION', CURRENT_TIMESTAMP);
INSERT INTO BRK_COURSE (uuid, branch_uuid, course_name, course_type, course_status, updated_by, updated_at, created_by,
                        created_at)
VALUES ('00000000-0000-0000-0000-000000000025'::UUID, '00000000-0000-0000-0000-000000000002'::UUID, 'Cambridge',
        'CAMBRIDGE', 'ACTIVE', 'MIGRATION', CURRENT_TIMESTAMP, 'MIGRATION', CURRENT_TIMESTAMP);
INSERT INTO BRK_COURSE (uuid, branch_uuid, course_name, course_type, course_status, updated_by, updated_at, created_by,
                        created_at)
VALUES ('00000000-0000-0000-0000-000000000026'::UUID, '00000000-0000-0000-0000-000000000002'::UUID, 'Online',
        'ONLINE', 'ACTIVE', 'MIGRATION', CURRENT_TIMESTAMP, 'MIGRATION', CURRENT_TIMESTAMP);

----- DEFAULT CLASSROOMS!!!! -----
INSERT INTO BRK_CLASSROOM (uuid, branch_uuid, classroom_id, classroom_name, classroom_type, classroom_status,
                           description,
                           updated_by, updated_at,
                           created_by, created_at)
VALUES ('00000000-0000-0000-0000-000000000031'::UUID, '00000000-0000-0000-0000-000000000001'::UUID,
        'briskytm_classroom_815744', 'Phòng 1',
        'OFFICE', 'ACTIVE', NULL, 'MIGRATION', CURRENT_TIMESTAMP, 'MIGRATION',
        CURRENT_TIMESTAMP);
INSERT INTO BRK_CLASSROOM (uuid, branch_uuid, classroom_id, classroom_name, classroom_type, classroom_status,
                           description,
                           updated_by, updated_at,
                           created_by, created_at)
VALUES ('00000000-0000-0000-0000-000000000032'::UUID, '00000000-0000-0000-0000-000000000001'::UUID,
        'briskytm_classroom_656970', 'Phòng 2',
        'OFFICE', 'ACTIVE', NULL, 'MIGRATION', CURRENT_TIMESTAMP, 'MIGRATION',
        CURRENT_TIMESTAMP);
INSERT INTO BRK_CLASSROOM (uuid, branch_uuid, classroom_id, classroom_name, classroom_type, classroom_status,
                           description,
                           updated_by, updated_at,
                           created_by, created_at)
VALUES ('00000000-0000-0000-0000-000000000033'::UUID, '00000000-0000-0000-0000-000000000001'::UUID,
        'briskytm_classroom_363669', 'Phòng 3',
        'OFFICE', 'ACTIVE', NULL, 'MIGRATION', CURRENT_TIMESTAMP, 'MIGRATION',
        CURRENT_TIMESTAMP);
INSERT INTO BRK_CLASSROOM (uuid, branch_uuid, classroom_id, classroom_name, classroom_type, classroom_status,
                           description,
                           updated_by, updated_at,
                           created_by, created_at)
VALUES ('00000000-0000-0000-0000-000000000034'::UUID, '00000000-0000-0000-0000-000000000001'::UUID,
        'briskytm_classroom_428950', 'Phòng 4',
        'OFFICE', 'ACTIVE', NULL, 'MIGRATION', CURRENT_TIMESTAMP, 'MIGRATION',
        CURRENT_TIMESTAMP);
INSERT INTO BRK_CLASSROOM (uuid, branch_uuid, classroom_id, classroom_name, classroom_type, classroom_status,
                           description,
                           updated_by, updated_at,
                           created_by, created_at)
VALUES ('00000000-0000-0000-0000-000000000035'::UUID, '00000000-0000-0000-0000-000000000002'::UUID,
        'briskyttd_classroom_840749', 'America (T2-trong)',
        'OFFICE', 'ACTIVE', NULL, 'MIGRATION', CURRENT_TIMESTAMP, 'MIGRATION',
        CURRENT_TIMESTAMP);
INSERT INTO BRK_CLASSROOM (uuid, branch_uuid, classroom_id, classroom_name, classroom_type, classroom_status,
                           description,
                           updated_by, updated_at,
                           created_by, created_at)
VALUES ('00000000-0000-0000-0000-000000000036'::UUID, '00000000-0000-0000-0000-000000000002'::UUID,
        'briskyttd_classroom_143489', 'Australia(T3-ngoài)',
        'OFFICE', 'ACTIVE', NULL, 'MIGRATION', CURRENT_TIMESTAMP, 'MIGRATION',
        CURRENT_TIMESTAMP);
INSERT INTO BRK_CLASSROOM (uuid, branch_uuid, classroom_id, classroom_name, classroom_type, classroom_status,
                           description,
                           updated_by, updated_at,
                           created_by, created_at)
VALUES ('00000000-0000-0000-0000-000000000037'::UUID, '00000000-0000-0000-0000-000000000002'::UUID,
        'briskyttd_classroom_784735', 'Canada (T3-trong)',
        'OFFICE', 'ACTIVE', NULL, 'MIGRATION', CURRENT_TIMESTAMP, 'MIGRATION',
        CURRENT_TIMESTAMP);
INSERT INTO BRK_CLASSROOM (uuid, branch_uuid, classroom_id, classroom_name, classroom_type, classroom_status,
                           description,
                           updated_by, updated_at,
                           created_by, created_at)
VALUES ('00000000-0000-0000-0000-000000000038'::UUID, '00000000-0000-0000-0000-000000000002'::UUID,
        'briskyttd_classroom_503323', 'England (T2-ngoài)',
        'OFFICE', 'ACTIVE', NULL, 'MIGRATION', CURRENT_TIMESTAMP, 'MIGRATION',
        CURRENT_TIMESTAMP);
INSERT INTO BRK_CLASSROOM (uuid, branch_uuid, classroom_id, classroom_name, classroom_type, classroom_status,
                           description,
                           updated_by, updated_at,
                           created_by, created_at)
VALUES ('00000000-0000-0000-0000-000000000039'::UUID, '00000000-0000-0000-0000-000000000002'::UUID,
        'briskyttd_classroom_434439', 'London',
        'OFFICE', 'ACTIVE', NULL, 'MIGRATION', CURRENT_TIMESTAMP, 'MIGRATION',
        CURRENT_TIMESTAMP);
INSERT INTO BRK_CLASSROOM (uuid, branch_uuid, classroom_id, classroom_name, classroom_type, classroom_status,
                           description,
                           updated_by, updated_at,
                           created_by, created_at)
VALUES ('00000000-0000-0000-0000-000000000040'::UUID, '00000000-0000-0000-0000-000000000002'::UUID,
        'briskyttd_classroom_604646', 'NewYork',
        'OFFICE', 'ACTIVE', NULL, 'MIGRATION', CURRENT_TIMESTAMP, 'MIGRATION',
        CURRENT_TIMESTAMP);
INSERT INTO BRK_CLASSROOM (uuid, branch_uuid, classroom_id, classroom_name, classroom_type, classroom_status,
                           description,
                           updated_by, updated_at,
                           created_by, created_at)
VALUES ('00000000-0000-0000-0000-000000000041'::UUID, '00000000-0000-0000-0000-000000000002'::UUID,
        'briskyttd_classroom_602154', 'NewZealand(T4-ngoài)',
        'OFFICE', 'ACTIVE', NULL, 'MIGRATION', CURRENT_TIMESTAMP, 'MIGRATION',
        CURRENT_TIMESTAMP);
INSERT INTO BRK_CLASSROOM (uuid, branch_uuid, classroom_id, classroom_name, classroom_type, classroom_status,
                           description,
                           updated_by, updated_at,
                           created_by, created_at)
VALUES ('00000000-0000-0000-0000-000000000042'::UUID, '00000000-0000-0000-0000-000000000002'::UUID,
        'briskyttd_classroom_179184', 'Paris(T4-trong)',
        'OFFICE', 'ACTIVE', NULL, 'MIGRATION', CURRENT_TIMESTAMP, 'MIGRATION',
        CURRENT_TIMESTAMP);
INSERT INTO BRK_CLASSROOM (uuid, branch_uuid, classroom_id, classroom_name, classroom_type, classroom_status,
                           description,
                           updated_by, updated_at,
                           created_by, created_at)
VALUES ('00000000-0000-0000-0000-000000000043'::UUID, '00000000-0000-0000-0000-000000000002'::UUID,
        'briskyttd_classroom_904393', 'Room',
        'OFFICE', 'ACTIVE', NULL, 'MIGRATION', CURRENT_TIMESTAMP, 'MIGRATION',
        CURRENT_TIMESTAMP);
INSERT INTO BRK_CLASSROOM (uuid, branch_uuid, classroom_id, classroom_name, classroom_type, classroom_status,
                           description,
                           updated_by, updated_at,
                           created_by, created_at)
VALUES ('00000000-0000-0000-0000-000000000044'::UUID, '00000000-0000-0000-0000-000000000002'::UUID,
        'briskyttd_classroom_207152', 'South Africa',
        'OFFICE', 'ACTIVE', NULL, 'MIGRATION', CURRENT_TIMESTAMP, 'MIGRATION',
        CURRENT_TIMESTAMP);
INSERT INTO BRK_CLASSROOM (uuid, branch_uuid, classroom_id, classroom_name, classroom_type, classroom_status,
                           description,
                           updated_by, updated_at,
                           created_by, created_at)
VALUES ('00000000-0000-0000-0000-000000000045'::UUID, '00000000-0000-0000-0000-000000000002'::UUID,
        'briskyttd_classroom_402131', 'Tầng 4',
        'OFFICE', 'INACTIVE', NULL, 'MIGRATION', CURRENT_TIMESTAMP, 'MIGRATION',
        CURRENT_TIMESTAMP);
INSERT INTO BRK_CLASSROOM (uuid, branch_uuid, classroom_id, classroom_name, classroom_type, classroom_status,
                           description,
                           updated_by, updated_at,
                           created_by, created_at)
VALUES ('00000000-0000-0000-0000-000000000046'::UUID, '00000000-0000-0000-0000-000000000002'::UUID,
        'briskyttd_classroom_359749', 'Zoom Jasmine',
        'ONLINE', 'INACTIVE', 'Phòng học qua Zoom Meeting ID: 735 102 2366 Passcode: 123456', 'MIGRATION',
        CURRENT_TIMESTAMP, 'MIGRATION',
        CURRENT_TIMESTAMP);
INSERT INTO BRK_CLASSROOM (uuid, branch_uuid, classroom_id, classroom_name, classroom_type, classroom_status,
                           description,
                           updated_by, updated_at,
                           created_by, created_at)
VALUES ('00000000-0000-0000-0000-000000000047'::UUID, '00000000-0000-0000-0000-000000000002'::UUID,
        'briskyttd_classroom_579436', 'Zoom lớp cô Moon',
        'ONLINE', 'INACTIVE', 'ID: 2689517688 Pass: 123456', 'MIGRATION', CURRENT_TIMESTAMP, 'MIGRATION',
        CURRENT_TIMESTAMP);
INSERT INTO BRK_CLASSROOM (uuid, branch_uuid, classroom_id, classroom_name, classroom_type, classroom_status,
                           description,
                           updated_by, updated_at,
                           created_by, created_at)
VALUES ('00000000-0000-0000-0000-000000000048'::UUID, '00000000-0000-0000-0000-000000000002'::UUID,
        'briskyttd_classroom_427678', 'Zoom Sunny 9',
        'ONLINE', 'INACTIVE', 'ID : 336 348 8154 Pass : 123456', 'MIGRATION', CURRENT_TIMESTAMP, 'MIGRATION',
        CURRENT_TIMESTAMP);