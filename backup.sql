--
-- PostgreSQL database dump
--

-- Dumped from database version 14.17 (Debian 14.17-1.pgdg120+1)
-- Dumped by pg_dump version 14.17 (Debian 14.17-1.pgdg120+1)

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- Name: brk_branch; Type: TABLE; Schema: public; Owner: admin
--

CREATE TABLE public.brk_branch (
    uuid uuid DEFAULT gen_random_uuid() NOT NULL,
    branch_id character varying(20) NOT NULL,
    branch_name character varying(100) NOT NULL,
    country_code character varying(2) NOT NULL,
    zip_code integer,
    state character varying(50),
    city character varying(50),
    address_1 character varying(50),
    address_2 character varying(50),
    address_3 character varying(50),
    updated_by character varying(512) NOT NULL,
    updated_at timestamp without time zone NOT NULL,
    created_by character varying(512) NOT NULL,
    created_at timestamp without time zone NOT NULL
);


ALTER TABLE public.brk_branch OWNER TO admin;

--
-- Name: brk_class; Type: TABLE; Schema: public; Owner: admin
--

CREATE TABLE public.brk_class (
    uuid uuid DEFAULT gen_random_uuid() NOT NULL,
    branch_uuid uuid NOT NULL,
    course_uuid uuid NOT NULL,
    class_id character varying(100) NOT NULL,
    class_name character varying(100) NOT NULL,
    class_type character varying(50) NOT NULL,
    start_date date NOT NULL,
    end_date date,
    class_status character varying(50) NOT NULL,
    updated_by character varying(512) NOT NULL,
    updated_at timestamp without time zone NOT NULL,
    created_by character varying(512) NOT NULL,
    created_at timestamp without time zone NOT NULL,
    class_age_level character varying(255)
);


ALTER TABLE public.brk_class OWNER TO admin;

--
-- Name: brk_class_audit_trail; Type: TABLE; Schema: public; Owner: admin
--

CREATE TABLE public.brk_class_audit_trail (
    uuid uuid DEFAULT gen_random_uuid() NOT NULL,
    class_uuid uuid NOT NULL,
    object_type character varying(100) NOT NULL,
    object_uuid uuid,
    object_id character varying(512),
    entity_reference_uuid uuid,
    entity_reference_name character varying(255),
    from_date date,
    to_date date,
    description character varying(512),
    updated_by character varying(512) NOT NULL,
    updated_at timestamp without time zone NOT NULL,
    created_by character varying(512) NOT NULL,
    created_at timestamp without time zone NOT NULL
);


ALTER TABLE public.brk_class_audit_trail OWNER TO admin;

--
-- Name: brk_class_schedule; Type: TABLE; Schema: public; Owner: admin
--

CREATE TABLE public.brk_class_schedule (
    uuid uuid DEFAULT gen_random_uuid() NOT NULL,
    class_uuid uuid NOT NULL,
    classroom_uuid uuid NOT NULL,
    teacher_uuid uuid NOT NULL,
    time_slot character varying(50) NOT NULL,
    week_day integer NOT NULL,
    start_date date NOT NULL,
    end_date date,
    learning_quantity integer DEFAULT 0,
    trial_quantity integer DEFAULT 0,
    in_debt_quantity integer DEFAULT 0,
    loa_quantity integer DEFAULT 0,
    skip_quantity integer DEFAULT 0,
    status character varying(50),
    description character varying(255),
    updated_by character varying(512) NOT NULL,
    updated_at timestamp without time zone NOT NULL,
    created_by character varying(512) NOT NULL,
    created_at timestamp without time zone NOT NULL,
    teacher_time_slot character varying(50),
    foreign_teacher_uuid uuid,
    foreign_teacher_time_slot character varying(50),
    teaching_assistant_uuid uuid,
    teaching_assistant_time_slot character varying(50),
    reviewer_uuid uuid,
    teacher_effective_date date,
    foreign_teacher_effective_date date,
    teaching_assistant_effective_date date,
    reviewer_effective_date date
);


ALTER TABLE public.brk_class_schedule OWNER TO admin;

--
-- Name: brk_class_schedule_history; Type: TABLE; Schema: public; Owner: admin
--

CREATE TABLE public.brk_class_schedule_history (
    uuid uuid DEFAULT gen_random_uuid() NOT NULL,
    class_schedule_uuid uuid NOT NULL,
    student_uuid uuid NOT NULL,
    makeup_teacher_uuid uuid,
    schedule_date date NOT NULL,
    absence_date date,
    makeup_date date,
    history_status character varying(50),
    description character varying(255),
    updated_by character varying(512) NOT NULL,
    updated_at timestamp without time zone NOT NULL,
    created_by character varying(512) NOT NULL,
    created_at timestamp without time zone NOT NULL,
    student_schedule_uuid uuid,
    origin_history_uuid uuid
);


ALTER TABLE public.brk_class_schedule_history OWNER TO admin;

--
-- Name: brk_classroom; Type: TABLE; Schema: public; Owner: admin
--

CREATE TABLE public.brk_classroom (
    uuid uuid DEFAULT gen_random_uuid() NOT NULL,
    branch_uuid uuid NOT NULL,
    classroom_id character varying(100) NOT NULL,
    classroom_name character varying(100) NOT NULL,
    classroom_type character varying(50),
    classroom_status character varying(50) NOT NULL,
    description character varying(255),
    updated_by character varying(512) NOT NULL,
    updated_at timestamp without time zone NOT NULL,
    created_by character varying(512) NOT NULL,
    created_at timestamp without time zone NOT NULL
);


ALTER TABLE public.brk_classroom OWNER TO admin;

--
-- Name: brk_course; Type: TABLE; Schema: public; Owner: admin
--

CREATE TABLE public.brk_course (
    uuid uuid DEFAULT gen_random_uuid() NOT NULL,
    branch_uuid uuid NOT NULL,
    course_name character varying(100) NOT NULL,
    course_type character varying(50) NOT NULL,
    course_status character varying(50) NOT NULL,
    updated_by character varying(512) NOT NULL,
    updated_at timestamp without time zone NOT NULL,
    created_by character varying(512) NOT NULL,
    created_at timestamp without time zone NOT NULL
);


ALTER TABLE public.brk_course OWNER TO admin;

--
-- Name: brk_holiday; Type: TABLE; Schema: public; Owner: admin
--

CREATE TABLE public.brk_holiday (
    uuid uuid DEFAULT gen_random_uuid() NOT NULL,
    name character varying(255) NOT NULL,
    start_date date NOT NULL,
    end_date date,
    notification character varying(255),
    excluded_schedule character varying(512),
    status character varying(50),
    description character varying(255),
    updated_by character varying(512) NOT NULL,
    updated_at timestamp without time zone NOT NULL,
    created_by character varying(512) NOT NULL,
    created_at timestamp without time zone NOT NULL
);


ALTER TABLE public.brk_holiday OWNER TO admin;

--
-- Name: brk_installment; Type: TABLE; Schema: public; Owner: admin
--

CREATE TABLE public.brk_installment (
    uuid uuid DEFAULT gen_random_uuid() NOT NULL,
    invoice_uuid uuid NOT NULL,
    paid_amount numeric(16,2),
    ordinal integer,
    status character varying(50),
    creation_date date,
    note character varying(255),
    updated_by character varying(512) NOT NULL,
    updated_at timestamp without time zone NOT NULL,
    created_by character varying(512) NOT NULL,
    created_at timestamp without time zone NOT NULL
);


ALTER TABLE public.brk_installment OWNER TO admin;

--
-- Name: brk_invoice; Type: TABLE; Schema: public; Owner: admin
--

CREATE TABLE public.brk_invoice (
    uuid uuid DEFAULT gen_random_uuid() NOT NULL,
    invoice_id character varying(256) NOT NULL,
    branch_uuid uuid NOT NULL,
    src_parent_uuid uuid,
    student_uuid uuid NOT NULL,
    origin_payment_uuid uuid,
    contract_type character varying(50),
    payment_method character varying(50),
    payment_type character varying(50),
    invoice_status character varying(50) NOT NULL,
    currency character varying(3),
    total_amount numeric(16,2) NOT NULL,
    discount_amount numeric(16,2),
    paid_amount numeric(16,2),
    paid_date date,
    creation_date date NOT NULL,
    creator_uuid uuid,
    completed_date date,
    updated_by character varying(512) NOT NULL,
    updated_at timestamp without time zone NOT NULL,
    created_by character varying(512) NOT NULL,
    created_at timestamp without time zone NOT NULL,
    note character varying(512)
);


ALTER TABLE public.brk_invoice OWNER TO admin;

--
-- Name: brk_order; Type: TABLE; Schema: public; Owner: admin
--

CREATE TABLE public.brk_order (
    uuid uuid DEFAULT gen_random_uuid() NOT NULL,
    invoice_uuid uuid NOT NULL,
    package_uuid uuid,
    class_uuid uuid,
    discount_amount numeric(16,2),
    status character varying(50),
    updated_by character varying(512) NOT NULL,
    updated_at timestamp without time zone NOT NULL,
    created_by character varying(512) NOT NULL,
    created_at timestamp without time zone NOT NULL,
    registered_sessions integer
);


ALTER TABLE public.brk_order OWNER TO admin;

--
-- Name: brk_package; Type: TABLE; Schema: public; Owner: admin
--

CREATE TABLE public.brk_package (
    uuid uuid DEFAULT gen_random_uuid() NOT NULL,
    package_name character varying(256) NOT NULL,
    package_type character varying(50) NOT NULL,
    single_price numeric(16,2),
    status character varying(50) NOT NULL,
    quantity integer NOT NULL,
    currency character varying(3),
    updated_by character varying(512) NOT NULL,
    updated_at timestamp without time zone NOT NULL,
    created_by character varying(512) NOT NULL,
    created_at timestamp without time zone NOT NULL,
    total_price numeric(16,2),
    branch_uuid uuid NOT NULL
);


ALTER TABLE public.brk_package OWNER TO admin;

--
-- Name: brk_store; Type: TABLE; Schema: public; Owner: admin
--

CREATE TABLE public.brk_store (
    uuid uuid DEFAULT gen_random_uuid() NOT NULL,
    package_uuid uuid NOT NULL,
    stock_quantity integer,
    updated_by character varying(512) NOT NULL,
    updated_at timestamp without time zone NOT NULL,
    created_by character varying(512) NOT NULL,
    created_at timestamp without time zone NOT NULL
);


ALTER TABLE public.brk_store OWNER TO admin;

--
-- Name: brk_store_history; Type: TABLE; Schema: public; Owner: admin
--

CREATE TABLE public.brk_store_history (
    uuid uuid DEFAULT gen_random_uuid() NOT NULL,
    store_uuid uuid NOT NULL,
    branch_uuid uuid,
    added_date date NOT NULL,
    received_user_uuid uuid,
    added_quantity integer,
    package_name character varying(256),
    updated_by character varying(512) NOT NULL,
    updated_at timestamp without time zone NOT NULL,
    created_by character varying(512) NOT NULL,
    created_at timestamp without time zone NOT NULL
);


ALTER TABLE public.brk_store_history OWNER TO admin;

--
-- Name: brk_student; Type: TABLE; Schema: public; Owner: admin
--

CREATE TABLE public.brk_student (
    uuid uuid DEFAULT gen_random_uuid() NOT NULL,
    branch_uuid uuid,
    parent_uuid uuid,
    username character varying(25) NOT NULL,
    display_name character varying(100),
    password character varying(100),
    first_name character varying(50),
    last_name character varying(50),
    dob date,
    gender character varying(7),
    country_code character varying(2),
    country character varying(50),
    mobile character varying(20) NOT NULL,
    email character varying(50),
    address_1 character varying(50),
    address_2 character varying(50),
    address_3 character varying(50),
    status character varying(50) NOT NULL,
    last_login timestamp without time zone,
    retry_times integer,
    status_updated_at timestamp without time zone NOT NULL,
    completed_classes integer,
    registered_classes integer,
    entrance_test_result character varying(256),
    referral_source character varying(50),
    note character varying(256),
    updated_by character varying(512) NOT NULL,
    updated_at timestamp without time zone NOT NULL,
    created_by character varying(512) NOT NULL,
    created_at timestamp without time zone NOT NULL,
    sub_note character varying(512),
    branch_uuids character varying(512),
    roles character varying(50) DEFAULT 'U_STUDENT'::character varying,
    start_date date,
    contract_link character varying(512),
    parent2_uuid uuid
);


ALTER TABLE public.brk_student OWNER TO admin;

--
-- Name: brk_student_class_history; Type: TABLE; Schema: public; Owner: admin
--

CREATE TABLE public.brk_student_class_history (
    uuid uuid DEFAULT gen_random_uuid() NOT NULL,
    class_uuid uuid NOT NULL,
    student_uuid uuid NOT NULL,
    reference_uuid uuid,
    update_quantity integer DEFAULT 0,
    update_type character varying(50) NOT NULL,
    start_date date,
    end_date date,
    note character varying(255),
    updated_by character varying(512) NOT NULL,
    updated_at timestamp without time zone NOT NULL,
    created_by character varying(512) NOT NULL,
    created_at timestamp without time zone NOT NULL,
    invoice_uuid uuid,
    status character varying(50) NOT NULL
);


ALTER TABLE public.brk_student_class_history OWNER TO admin;

--
-- Name: brk_student_debt; Type: TABLE; Schema: public; Owner: admin
--

CREATE TABLE public.brk_student_debt (
    uuid uuid DEFAULT gen_random_uuid() NOT NULL,
    branch_uuid uuid NOT NULL,
    student_uuid uuid NOT NULL,
    class_uuid uuid NOT NULL,
    student_schedule_uuid uuid,
    invoice_uuid uuid,
    debt_dates character varying(512),
    debt_type character varying(50) NOT NULL,
    status character varying(50) NOT NULL,
    note character varying(512),
    updated_by character varying(512) NOT NULL,
    updated_at timestamp without time zone NOT NULL,
    created_by character varying(512) NOT NULL,
    created_at timestamp without time zone NOT NULL
);


ALTER TABLE public.brk_student_debt OWNER TO admin;

--
-- Name: brk_student_schedule; Type: TABLE; Schema: public; Owner: admin
--

CREATE TABLE public.brk_student_schedule (
    uuid uuid DEFAULT gen_random_uuid() NOT NULL,
    classroom_uuid uuid NOT NULL,
    teacher_uuid uuid NOT NULL,
    time_slot character varying(50) NOT NULL,
    week_day integer NOT NULL,
    student_uuid uuid NOT NULL,
    class_schedule_uuid uuid NOT NULL,
    student_schedule_status character varying(50) NOT NULL,
    registered_quantity integer DEFAULT 0,
    completed_quantity integer DEFAULT 0,
    loa_quantity integer DEFAULT 0,
    transfer_quantity integer DEFAULT 0,
    start_date date NOT NULL,
    end_date date,
    loa_effective_date date,
    description character varying(255),
    updated_by character varying(512) NOT NULL,
    updated_at timestamp without time zone NOT NULL,
    created_by character varying(512) NOT NULL,
    created_at timestamp without time zone NOT NULL,
    old_end_date date
);


ALTER TABLE public.brk_student_schedule OWNER TO admin;

--
-- Name: brk_teacher; Type: TABLE; Schema: public; Owner: admin
--

CREATE TABLE public.brk_teacher (
    uuid uuid DEFAULT gen_random_uuid() NOT NULL,
    branch_uuid uuid,
    username character varying(25) NOT NULL,
    display_name character varying(100),
    password character varying(100),
    first_name character varying(50),
    last_name character varying(50),
    dob date,
    gender character varying(7),
    country_code character varying(2),
    country character varying(50),
    mobile character varying(20) NOT NULL,
    email character varying(50),
    address_1 character varying(50),
    address_2 character varying(50),
    address_3 character varying(50),
    status character varying(50) NOT NULL,
    last_login timestamp without time zone,
    retry_times integer,
    native_language character varying(50),
    fluent_languages character varying(200),
    updated_by character varying(512) NOT NULL,
    updated_at timestamp without time zone NOT NULL,
    created_by character varying(512) NOT NULL,
    created_at timestamp without time zone NOT NULL,
    branch_uuids character varying(512),
    roles character varying(50) DEFAULT 'T_NATIVE'::character varying,
    start_date date,
    contract_link character varying(512),
    teacher_schedule_color character varying(7)
);


ALTER TABLE public.brk_teacher OWNER TO admin;

--
-- Name: brk_user; Type: TABLE; Schema: public; Owner: admin
--

CREATE TABLE public.brk_user (
    uuid uuid DEFAULT gen_random_uuid() NOT NULL,
    branch_uuid uuid,
    username character varying(25) NOT NULL,
    display_name character varying(100),
    password character varying(100),
    first_name character varying(50),
    last_name character varying(50),
    dob date,
    gender character varying(7),
    country_code character varying(2),
    country character varying(50),
    mobile character varying(20) NOT NULL,
    email character varying(50),
    address_1 character varying(50),
    address_2 character varying(50),
    address_3 character varying(50),
    status character varying(50) NOT NULL,
    last_login timestamp without time zone,
    retry_times integer,
    roles character varying(50),
    updated_by character varying(512) NOT NULL,
    updated_at timestamp without time zone NOT NULL,
    created_by character varying(512) NOT NULL,
    created_at timestamp without time zone NOT NULL,
    branch_uuids character varying(512),
    start_date date,
    contract_link character varying(512)
);


ALTER TABLE public.brk_user OWNER TO admin;

--
-- Name: flyway_schema_history; Type: TABLE; Schema: public; Owner: admin
--

CREATE TABLE public.flyway_schema_history (
    installed_rank integer NOT NULL,
    version character varying(50),
    description character varying(200) NOT NULL,
    type character varying(20) NOT NULL,
    script character varying(1000) NOT NULL,
    checksum integer,
    installed_by character varying(100) NOT NULL,
    installed_on timestamp without time zone DEFAULT now() NOT NULL,
    execution_time integer NOT NULL,
    success boolean NOT NULL
);


ALTER TABLE public.flyway_schema_history OWNER TO admin;

--
-- Data for Name: brk_branch; Type: TABLE DATA; Schema: public; Owner: admin
--

COPY public.brk_branch (uuid, branch_id, branch_name, country_code, zip_code, state, city, address_1, address_2, address_3, updated_by, updated_at, created_by, created_at) FROM stdin;
00000000-0000-0000-0000-000000000001	briskytm	Brisky Tây Mỗ	VN	\N	Vietnam	\N	\N	\N	\N	MIGRATION	2025-04-29 15:42:24.391841	MIGRATION	2025-04-29 15:42:24.391841
00000000-0000-0000-0000-000000000002	briskyttd	Brisky Tân Tây Đô	VN	\N	Vietnam	\N	\N	\N	\N	MIGRATION	2025-04-29 15:42:24.391841	MIGRATION	2025-04-29 15:42:24.391841
11111111-0000-0000-0000-000000000001	briskytestcenter	Brisky Test Center	VN	\N	Vietnam	\N	\N	\N	\N	MIGRATION	2025-04-29 15:42:24.430417	MIGRATION	2025-04-29 15:42:24.430417
\.


--
-- Data for Name: brk_class; Type: TABLE DATA; Schema: public; Owner: admin
--

COPY public.brk_class (uuid, branch_uuid, course_uuid, class_id, class_name, class_type, start_date, end_date, class_status, updated_by, updated_at, created_by, created_at, class_age_level) FROM stdin;
\.


--
-- Data for Name: brk_class_audit_trail; Type: TABLE DATA; Schema: public; Owner: admin
--

COPY public.brk_class_audit_trail (uuid, class_uuid, object_type, object_uuid, object_id, entity_reference_uuid, entity_reference_name, from_date, to_date, description, updated_by, updated_at, created_by, created_at) FROM stdin;
\.


--
-- Data for Name: brk_class_schedule; Type: TABLE DATA; Schema: public; Owner: admin
--

COPY public.brk_class_schedule (uuid, class_uuid, classroom_uuid, teacher_uuid, time_slot, week_day, start_date, end_date, learning_quantity, trial_quantity, in_debt_quantity, loa_quantity, skip_quantity, status, description, updated_by, updated_at, created_by, created_at, teacher_time_slot, foreign_teacher_uuid, foreign_teacher_time_slot, teaching_assistant_uuid, teaching_assistant_time_slot, reviewer_uuid, teacher_effective_date, foreign_teacher_effective_date, teaching_assistant_effective_date, reviewer_effective_date) FROM stdin;
\.


--
-- Data for Name: brk_class_schedule_history; Type: TABLE DATA; Schema: public; Owner: admin
--

COPY public.brk_class_schedule_history (uuid, class_schedule_uuid, student_uuid, makeup_teacher_uuid, schedule_date, absence_date, makeup_date, history_status, description, updated_by, updated_at, created_by, created_at, student_schedule_uuid, origin_history_uuid) FROM stdin;
\.


--
-- Data for Name: brk_classroom; Type: TABLE DATA; Schema: public; Owner: admin
--

COPY public.brk_classroom (uuid, branch_uuid, classroom_id, classroom_name, classroom_type, classroom_status, description, updated_by, updated_at, created_by, created_at) FROM stdin;
00000000-0000-0000-0000-000000000031	00000000-0000-0000-0000-000000000001	briskytm_classroom_815744	Phòng 1	OFFICE	ACTIVE	\N	MIGRATION	2025-04-29 15:42:24.391841	MIGRATION	2025-04-29 15:42:24.391841
00000000-0000-0000-0000-000000000032	00000000-0000-0000-0000-000000000001	briskytm_classroom_656970	Phòng 2	OFFICE	ACTIVE	\N	MIGRATION	2025-04-29 15:42:24.391841	MIGRATION	2025-04-29 15:42:24.391841
00000000-0000-0000-0000-000000000033	00000000-0000-0000-0000-000000000001	briskytm_classroom_363669	Phòng 3	OFFICE	ACTIVE	\N	MIGRATION	2025-04-29 15:42:24.391841	MIGRATION	2025-04-29 15:42:24.391841
00000000-0000-0000-0000-000000000034	00000000-0000-0000-0000-000000000001	briskytm_classroom_428950	Phòng 4	OFFICE	ACTIVE	\N	MIGRATION	2025-04-29 15:42:24.391841	MIGRATION	2025-04-29 15:42:24.391841
00000000-0000-0000-0000-000000000035	00000000-0000-0000-0000-000000000002	briskyttd_classroom_840749	America (T2-trong)	OFFICE	ACTIVE	\N	MIGRATION	2025-04-29 15:42:24.391841	MIGRATION	2025-04-29 15:42:24.391841
00000000-0000-0000-0000-000000000036	00000000-0000-0000-0000-000000000002	briskyttd_classroom_143489	Australia(T3-ngoài)	OFFICE	ACTIVE	\N	MIGRATION	2025-04-29 15:42:24.391841	MIGRATION	2025-04-29 15:42:24.391841
00000000-0000-0000-0000-000000000037	00000000-0000-0000-0000-000000000002	briskyttd_classroom_784735	Canada (T3-trong)	OFFICE	ACTIVE	\N	MIGRATION	2025-04-29 15:42:24.391841	MIGRATION	2025-04-29 15:42:24.391841
00000000-0000-0000-0000-000000000038	00000000-0000-0000-0000-000000000002	briskyttd_classroom_503323	England (T2-ngoài)	OFFICE	ACTIVE	\N	MIGRATION	2025-04-29 15:42:24.391841	MIGRATION	2025-04-29 15:42:24.391841
00000000-0000-0000-0000-000000000039	00000000-0000-0000-0000-000000000002	briskyttd_classroom_434439	London	OFFICE	ACTIVE	\N	MIGRATION	2025-04-29 15:42:24.391841	MIGRATION	2025-04-29 15:42:24.391841
00000000-0000-0000-0000-000000000040	00000000-0000-0000-0000-000000000002	briskyttd_classroom_604646	NewYork	OFFICE	ACTIVE	\N	MIGRATION	2025-04-29 15:42:24.391841	MIGRATION	2025-04-29 15:42:24.391841
00000000-0000-0000-0000-000000000041	00000000-0000-0000-0000-000000000002	briskyttd_classroom_602154	NewZealand(T4-ngoài)	OFFICE	ACTIVE	\N	MIGRATION	2025-04-29 15:42:24.391841	MIGRATION	2025-04-29 15:42:24.391841
00000000-0000-0000-0000-000000000042	00000000-0000-0000-0000-000000000002	briskyttd_classroom_179184	Paris(T4-trong)	OFFICE	ACTIVE	\N	MIGRATION	2025-04-29 15:42:24.391841	MIGRATION	2025-04-29 15:42:24.391841
00000000-0000-0000-0000-000000000043	00000000-0000-0000-0000-000000000002	briskyttd_classroom_904393	Room	OFFICE	ACTIVE	\N	MIGRATION	2025-04-29 15:42:24.391841	MIGRATION	2025-04-29 15:42:24.391841
00000000-0000-0000-0000-000000000044	00000000-0000-0000-0000-000000000002	briskyttd_classroom_207152	South Africa	OFFICE	ACTIVE	\N	MIGRATION	2025-04-29 15:42:24.391841	MIGRATION	2025-04-29 15:42:24.391841
00000000-0000-0000-0000-000000000045	00000000-0000-0000-0000-000000000002	briskyttd_classroom_402131	Tầng 4	OFFICE	INACTIVE	\N	MIGRATION	2025-04-29 15:42:24.391841	MIGRATION	2025-04-29 15:42:24.391841
00000000-0000-0000-0000-000000000046	00000000-0000-0000-0000-000000000002	briskyttd_classroom_359749	Zoom Jasmine	ONLINE	INACTIVE	Phòng học qua Zoom Meeting ID: 735 102 2366 Passcode: 123456	MIGRATION	2025-04-29 15:42:24.391841	MIGRATION	2025-04-29 15:42:24.391841
00000000-0000-0000-0000-000000000047	00000000-0000-0000-0000-000000000002	briskyttd_classroom_579436	Zoom lớp cô Moon	ONLINE	INACTIVE	ID: 2689517688 Pass: 123456	MIGRATION	2025-04-29 15:42:24.391841	MIGRATION	2025-04-29 15:42:24.391841
00000000-0000-0000-0000-000000000048	00000000-0000-0000-0000-000000000002	briskyttd_classroom_427678	Zoom Sunny 9	ONLINE	INACTIVE	ID : 336 348 8154 Pass : 123456	MIGRATION	2025-04-29 15:42:24.391841	MIGRATION	2025-04-29 15:42:24.391841
11111111-0000-0000-0000-000000000031	11111111-0000-0000-0000-000000000001	briskytestcenter_classroom_840749	America (T2-trong)	OFFICE	ACTIVE	\N	MIGRATION	2025-04-29 15:42:24.430417	MIGRATION	2025-04-29 15:42:24.430417
11111111-0000-0000-0000-000000000032	11111111-0000-0000-0000-000000000001	briskytestcenter_classroom_143489	Australia(T3-ngoài)	OFFICE	ACTIVE	\N	MIGRATION	2025-04-29 15:42:24.430417	MIGRATION	2025-04-29 15:42:24.430417
11111111-0000-0000-0000-000000000033	11111111-0000-0000-0000-000000000001	briskytestcenter_classroom_784735	Canada (T3-trong)	OFFICE	ACTIVE	\N	MIGRATION	2025-04-29 15:42:24.430417	MIGRATION	2025-04-29 15:42:24.430417
11111111-0000-0000-0000-000000000034	11111111-0000-0000-0000-000000000001	briskytestcenter_classroom_503323	England (T2-ngoài)	OFFICE	ACTIVE	\N	MIGRATION	2025-04-29 15:42:24.430417	MIGRATION	2025-04-29 15:42:24.430417
11111111-0000-0000-0000-000000000035	11111111-0000-0000-0000-000000000001	briskytestcenter_classroom_434439	London	OFFICE	ACTIVE	\N	MIGRATION	2025-04-29 15:42:24.430417	MIGRATION	2025-04-29 15:42:24.430417
\.


--
-- Data for Name: brk_course; Type: TABLE DATA; Schema: public; Owner: admin
--

COPY public.brk_course (uuid, branch_uuid, course_name, course_type, course_status, updated_by, updated_at, created_by, created_at) FROM stdin;
00000000-0000-0000-0000-000000000021	00000000-0000-0000-0000-000000000001	Khoá Học IELTS	IELTS	ACTIVE	MIGRATION	2025-04-29 15:42:24.391841	MIGRATION	2025-04-29 15:42:24.391841
00000000-0000-0000-0000-000000000022	00000000-0000-0000-0000-000000000001	Cambridge	CAMBRIDGE	ACTIVE	MIGRATION	2025-04-29 15:42:24.391841	MIGRATION	2025-04-29 15:42:24.391841
00000000-0000-0000-0000-000000000023	00000000-0000-0000-0000-000000000001	Online	ONLINE	ACTIVE	MIGRATION	2025-04-29 15:42:24.391841	MIGRATION	2025-04-29 15:42:24.391841
00000000-0000-0000-0000-000000000024	00000000-0000-0000-0000-000000000002	Khoá Học IELTS	IELTS	ACTIVE	MIGRATION	2025-04-29 15:42:24.391841	MIGRATION	2025-04-29 15:42:24.391841
00000000-0000-0000-0000-000000000025	00000000-0000-0000-0000-000000000002	Cambridge	CAMBRIDGE	ACTIVE	MIGRATION	2025-04-29 15:42:24.391841	MIGRATION	2025-04-29 15:42:24.391841
00000000-0000-0000-0000-000000000026	00000000-0000-0000-0000-000000000002	Online	ONLINE	ACTIVE	MIGRATION	2025-04-29 15:42:24.391841	MIGRATION	2025-04-29 15:42:24.391841
11111111-0000-0000-0000-000000000021	11111111-0000-0000-0000-000000000001	Khoá Học IELTS	IELTS	ACTIVE	MIGRATION	2025-04-29 15:42:24.430417	MIGRATION	2025-04-29 15:42:24.430417
11111111-0000-0000-0000-000000000022	11111111-0000-0000-0000-000000000001	Cambridge	CAMBRIDGE	ACTIVE	MIGRATION	2025-04-29 15:42:24.430417	MIGRATION	2025-04-29 15:42:24.430417
11111111-0000-0000-0000-000000000023	11111111-0000-0000-0000-000000000001	Online	ONLINE	ACTIVE	MIGRATION	2025-04-29 15:42:24.430417	MIGRATION	2025-04-29 15:42:24.430417
\.


--
-- Data for Name: brk_holiday; Type: TABLE DATA; Schema: public; Owner: admin
--

COPY public.brk_holiday (uuid, name, start_date, end_date, notification, excluded_schedule, status, description, updated_by, updated_at, created_by, created_at) FROM stdin;
\.


--
-- Data for Name: brk_installment; Type: TABLE DATA; Schema: public; Owner: admin
--

COPY public.brk_installment (uuid, invoice_uuid, paid_amount, ordinal, status, creation_date, note, updated_by, updated_at, created_by, created_at) FROM stdin;
\.


--
-- Data for Name: brk_invoice; Type: TABLE DATA; Schema: public; Owner: admin
--

COPY public.brk_invoice (uuid, invoice_id, branch_uuid, src_parent_uuid, student_uuid, origin_payment_uuid, contract_type, payment_method, payment_type, invoice_status, currency, total_amount, discount_amount, paid_amount, paid_date, creation_date, creator_uuid, completed_date, updated_by, updated_at, created_by, created_at, note) FROM stdin;
\.


--
-- Data for Name: brk_order; Type: TABLE DATA; Schema: public; Owner: admin
--

COPY public.brk_order (uuid, invoice_uuid, package_uuid, class_uuid, discount_amount, status, updated_by, updated_at, created_by, created_at, registered_sessions) FROM stdin;
\.


--
-- Data for Name: brk_package; Type: TABLE DATA; Schema: public; Owner: admin
--

COPY public.brk_package (uuid, package_name, package_type, single_price, status, quantity, currency, updated_by, updated_at, created_by, created_at, total_price, branch_uuid) FROM stdin;
\.


--
-- Data for Name: brk_store; Type: TABLE DATA; Schema: public; Owner: admin
--

COPY public.brk_store (uuid, package_uuid, stock_quantity, updated_by, updated_at, created_by, created_at) FROM stdin;
\.


--
-- Data for Name: brk_store_history; Type: TABLE DATA; Schema: public; Owner: admin
--

COPY public.brk_store_history (uuid, store_uuid, branch_uuid, added_date, received_user_uuid, added_quantity, package_name, updated_by, updated_at, created_by, created_at) FROM stdin;
\.


--
-- Data for Name: brk_student; Type: TABLE DATA; Schema: public; Owner: admin
--

COPY public.brk_student (uuid, branch_uuid, parent_uuid, username, display_name, password, first_name, last_name, dob, gender, country_code, country, mobile, email, address_1, address_2, address_3, status, last_login, retry_times, status_updated_at, completed_classes, registered_classes, entrance_test_result, referral_source, note, updated_by, updated_at, created_by, created_at, sub_note, branch_uuids, roles, start_date, contract_link, parent2_uuid) FROM stdin;
\.


--
-- Data for Name: brk_student_class_history; Type: TABLE DATA; Schema: public; Owner: admin
--

COPY public.brk_student_class_history (uuid, class_uuid, student_uuid, reference_uuid, update_quantity, update_type, start_date, end_date, note, updated_by, updated_at, created_by, created_at, invoice_uuid, status) FROM stdin;
\.


--
-- Data for Name: brk_student_debt; Type: TABLE DATA; Schema: public; Owner: admin
--

COPY public.brk_student_debt (uuid, branch_uuid, student_uuid, class_uuid, student_schedule_uuid, invoice_uuid, debt_dates, debt_type, status, note, updated_by, updated_at, created_by, created_at) FROM stdin;
\.


--
-- Data for Name: brk_student_schedule; Type: TABLE DATA; Schema: public; Owner: admin
--

COPY public.brk_student_schedule (uuid, classroom_uuid, teacher_uuid, time_slot, week_day, student_uuid, class_schedule_uuid, student_schedule_status, registered_quantity, completed_quantity, loa_quantity, transfer_quantity, start_date, end_date, loa_effective_date, description, updated_by, updated_at, created_by, created_at, old_end_date) FROM stdin;
\.


--
-- Data for Name: brk_teacher; Type: TABLE DATA; Schema: public; Owner: admin
--

COPY public.brk_teacher (uuid, branch_uuid, username, display_name, password, first_name, last_name, dob, gender, country_code, country, mobile, email, address_1, address_2, address_3, status, last_login, retry_times, native_language, fluent_languages, updated_by, updated_at, created_by, created_at, branch_uuids, roles, start_date, contract_link, teacher_schedule_color) FROM stdin;
11111111-0000-0000-0000-000000000041	11111111-0000-0000-0000-000000000001	teacherA	\N	$2a$12$ScmJ7qk8X2SM2zF6C0p4ReJql9FS58K/oEYWqq1Drrtk1WIVlTY9u	Dương Thị	Thanh	\N	FEMALE	VN	\N	-	\N	\N	\N	\N	ACTIVE	\N	0	\N	\N	MIGRATION	2025-04-29 15:42:24.430417	MIGRATION	2025-04-29 15:42:24.430417	[11111111-0000-0000-0000-000000000001]	T_NATIVE	\N	\N	\N
11111111-0000-0000-0000-000000000042	11111111-0000-0000-0000-000000000001	teacherB	Hanna	$2a$12$ScmJ7qk8X2SM2zF6C0p4ReJql9FS58K/oEYWqq1Drrtk1WIVlTY9u	Nguyễn Thị Thu	Hà	\N	FEMALE	VN	\N	-	\N	\N	\N	\N	ACTIVE	\N	0	\N	\N	MIGRATION	2025-04-29 15:42:24.430417	MIGRATION	2025-04-29 15:42:24.430417	[11111111-0000-0000-0000-000000000001]	T_NATIVE	\N	\N	\N
11111111-0000-0000-0000-000000000043	11111111-0000-0000-0000-000000000001	teacherC	Tracy	$2a$12$ScmJ7qk8X2SM2zF6C0p4ReJql9FS58K/oEYWqq1Drrtk1WIVlTY9u	Lê Hoàng Diệu	Hiền	\N	FEMALE	VN	\N	-	\N	\N	\N	\N	ACTIVE	\N	0	\N	\N	MIGRATION	2025-04-29 15:42:24.430417	MIGRATION	2025-04-29 15:42:24.430417	[11111111-0000-0000-0000-000000000001]	T_NATIVE	\N	\N	\N
11111111-0000-0000-0000-000000000044	11111111-0000-0000-0000-000000000001	teacherD	Lana	$2a$12$ScmJ7qk8X2SM2zF6C0p4ReJql9FS58K/oEYWqq1Drrtk1WIVlTY9u	\N	\N	\N	FEMALE	VN	\N	-	\N	\N	\N	\N	ACTIVE	\N	0	\N	\N	MIGRATION	2025-04-29 15:42:24.430417	MIGRATION	2025-04-29 15:42:24.430417	[11111111-0000-0000-0000-000000000001]	T_NATIVE	\N	\N	\N
11111111-0000-0000-0000-000000000045	11111111-0000-0000-0000-000000000001	teacherE	Anna	$2a$12$ScmJ7qk8X2SM2zF6C0p4ReJql9FS58K/oEYWqq1Drrtk1WIVlTY9u	Đinh Thị	 Ngoan	\N	FEMALE	VN	\N	-	\N	\N	\N	\N	ACTIVE	\N	0	\N	\N	MIGRATION	2025-04-29 15:42:24.430417	MIGRATION	2025-04-29 15:42:24.430417	[11111111-0000-0000-0000-000000000001]	T_NATIVE	\N	\N	\N
\.


--
-- Data for Name: brk_user; Type: TABLE DATA; Schema: public; Owner: admin
--

COPY public.brk_user (uuid, branch_uuid, username, display_name, password, first_name, last_name, dob, gender, country_code, country, mobile, email, address_1, address_2, address_3, status, last_login, retry_times, roles, updated_by, updated_at, created_by, created_at, branch_uuids, start_date, contract_link) FROM stdin;
00000000-0000-0000-0000-000000000011	\N	sysadmin	admin	$2y$12$7DegkPosM9hbSDUmBOkNC.7ZpG0I2EtEpFJi1wZrYaKwf05dlA6QK	System	Administrator	\N	UNKNOWN	VN	\N	01234567890	sysadmin@brisky.com	\N	\N	\N	ACTIVE	\N	0	ADMINISTRATOR	MIGRATION	2025-04-29 15:42:24.391841	MIGRATION	2025-04-29 15:42:24.391841	[00000000-0000-0000-0000-000000000001,00000000-0000-0000-0000-000000000002,11111111-0000-0000-0000-000000000001]	\N	\N
\.


--
-- Data for Name: flyway_schema_history; Type: TABLE DATA; Schema: public; Owner: admin
--

COPY public.flyway_schema_history (installed_rank, version, description, type, script, checksum, installed_by, installed_on, execution_time, success) FROM stdin;
1	1.0.0	DDL schema initialization	SQL	V1.0.0__DDL_schema_initialization.sql	-118057263	admin	2025-04-29 15:42:24.217676	53	t
2	1.0.1	DDL financial tables initialization	SQL	V1.0.1__DDL_financial_tables_initialization.sql	510292026	admin	2025-04-29 15:42:24.328349	11	t
3	1.0.2	DDL FK constraints	SQL	V1.0.2__DDL_FK_constraints.sql	214085588	admin	2025-04-29 15:42:24.350281	17	t
4	1.0.3	DML critical data initialization	SQL	V1.0.3__DML_critical_data_initialization.sql	1460127303	admin	2025-04-29 15:42:24.376502	15	t
5	1.0.4	DML add data test branch	SQL	V1.0.4__DML_add_data_test_branch.sql	249821209	admin	2025-04-29 15:42:24.417675	6	t
6	1.0.5	DDL new table installment	SQL	V1.0.5__DDL_new_table_installment.sql	-1115160073	admin	2025-04-29 15:42:24.451657	6	t
7	1.0.6	new column student schedule status in history	SQL	V1.0.6__new_column_student_schedule_status_in_history.sql	-1750717794	admin	2025-04-29 15:42:24.463364	7	t
8	1.0.7	new column total price in package	SQL	V1.0.7__new_column_total_price_in_package.sql	-1042109412	admin	2025-04-29 15:42:24.479666	2	t
9	1.0.8	new column branch uuid in package	SQL	V1.0.8__new_column_branch_uuid_in_package.sql	1241846746	admin	2025-04-29 15:42:24.488177	5	t
10	1.0.9	new column invoice uuid in history	SQL	V1.0.9__new_column_invoice_uuid_in_history.sql	1416214206	admin	2025-04-29 15:42:24.506263	2	t
11	1.0.10	new column registered sessions in order	SQL	V1.0.10__new_column_registered_sessions_in_order.sql	-1264025916	admin	2025-04-29 15:42:24.519239	1	t
12	1.0.11	DDL init student debt table	SQL	V1.0.11__DDL_init_student_debt_table.sql	-1681624728	admin	2025-04-29 15:42:24.524166	5	t
13	1.0.12	DDL add column status student class history	SQL	V1.0.12__DDL_add_column_status_student_class_history.sql	-77769693	admin	2025-04-29 15:42:24.533764	1	t
14	1.0.13	DDL add column note2 student	SQL	V1.0.13__DDL_add_column_note2_student.sql	-783296875	admin	2025-04-29 15:42:24.541369	1	t
15	1.0.14	DDL add column old end date student schedule	SQL	V1.0.14__DDL_add_column_old_end_date_student_schedule.sql	-1957477722	admin	2025-04-29 15:42:24.547328	5	t
16	2.0.0	DDL add column branch uuids user tables	SQL	V2.0.0__DDL_add_column_branch_uuids_user_tables.sql	-187925745	admin	2025-04-29 15:42:24.55637	3	t
17	2.0.1	DDL add missing column roles user tables	SQL	V2.0.1__DDL_add_missing_column_roles_user_tables.sql	-1006784922	admin	2025-04-29 15:42:24.566044	7	t
18	2.0.2	DDL add new column start date and contract link user tables	SQL	V2.0.2__DDL_add_new_column_start_date_and_contract_link_user_tables.sql	1774146380	admin	2025-04-29 15:42:24.57923	1	t
19	2.0.3	DDL add new column teacher schedule color	SQL	V2.0.3__DDL_add_new_column_teacher_schedule_color.sql	1322191359	admin	2025-04-29 15:42:24.584366	3	t
20	2.0.4	DDL new table class audit trail	SQL	V2.0.4__DDL_new_table_class_audit_trail.sql	506202869	admin	2025-04-29 15:42:24.593117	3	t
21	2.0.5	DDL add new columns schedule table	SQL	V2.0.5__DDL_add_new_columns_schedule_table.sql	1817501040	admin	2025-04-29 15:42:24.607667	1	t
22	2.0.6	DDL drop not null user tables	SQL	V2.0.6__DDL_drop_not_null_user_tables.sql	-1507047646	admin	2025-04-29 15:42:24.616871	1	t
23	2.0.7	DDL add teachers effective date class schedule table	SQL	V2.0.7__DDL_add_teachers_effective_date_class_schedule_table.sql	82655983	admin	2025-04-29 15:42:24.623003	1	t
24	2.0.8	DDL add column note invoice table	SQL	V2.0.8__DDL_add_column_note_invoice_table.sql	-1034519163	admin	2025-04-29 15:42:24.629836	2	t
25	2.0.9	DDL add new column parent2 uuid student table	SQL	V2.0.9__DDL_add_new_column_parent2_uuid_student_table.sql	-225847457	admin	2025-04-29 15:42:24.636047	3	t
26	2.0.10	DDL add new store tables	SQL	V2.0.10__DDL_add_new_store_tables.sql	193972294	admin	2025-04-29 15:42:24.645052	9	t
27	2.0.11	DDL add new column history table	SQL	V2.0.11__DDL_add_new_column_history_table.sql	2069990122	admin	2025-04-29 15:42:24.659866	1	t
\.


--
-- Name: brk_branch brk_branch_branch_id_key; Type: CONSTRAINT; Schema: public; Owner: admin
--

ALTER TABLE ONLY public.brk_branch
    ADD CONSTRAINT brk_branch_branch_id_key UNIQUE (branch_id);


--
-- Name: brk_branch brk_branch_pkey; Type: CONSTRAINT; Schema: public; Owner: admin
--

ALTER TABLE ONLY public.brk_branch
    ADD CONSTRAINT brk_branch_pkey PRIMARY KEY (uuid);


--
-- Name: brk_class_audit_trail brk_class_audit_trail_pkey; Type: CONSTRAINT; Schema: public; Owner: admin
--

ALTER TABLE ONLY public.brk_class_audit_trail
    ADD CONSTRAINT brk_class_audit_trail_pkey PRIMARY KEY (uuid);


--
-- Name: brk_class brk_class_class_id_key; Type: CONSTRAINT; Schema: public; Owner: admin
--

ALTER TABLE ONLY public.brk_class
    ADD CONSTRAINT brk_class_class_id_key UNIQUE (class_id);


--
-- Name: brk_class brk_class_pkey; Type: CONSTRAINT; Schema: public; Owner: admin
--

ALTER TABLE ONLY public.brk_class
    ADD CONSTRAINT brk_class_pkey PRIMARY KEY (uuid);


--
-- Name: brk_class_schedule_history brk_class_schedule_history_pkey; Type: CONSTRAINT; Schema: public; Owner: admin
--

ALTER TABLE ONLY public.brk_class_schedule_history
    ADD CONSTRAINT brk_class_schedule_history_pkey PRIMARY KEY (uuid);


--
-- Name: brk_class_schedule brk_class_schedule_pkey; Type: CONSTRAINT; Schema: public; Owner: admin
--

ALTER TABLE ONLY public.brk_class_schedule
    ADD CONSTRAINT brk_class_schedule_pkey PRIMARY KEY (uuid);


--
-- Name: brk_classroom brk_classroom_classroom_id_key; Type: CONSTRAINT; Schema: public; Owner: admin
--

ALTER TABLE ONLY public.brk_classroom
    ADD CONSTRAINT brk_classroom_classroom_id_key UNIQUE (classroom_id);


--
-- Name: brk_classroom brk_classroom_pkey; Type: CONSTRAINT; Schema: public; Owner: admin
--

ALTER TABLE ONLY public.brk_classroom
    ADD CONSTRAINT brk_classroom_pkey PRIMARY KEY (uuid);


--
-- Name: brk_course brk_course_pkey; Type: CONSTRAINT; Schema: public; Owner: admin
--

ALTER TABLE ONLY public.brk_course
    ADD CONSTRAINT brk_course_pkey PRIMARY KEY (uuid);


--
-- Name: brk_holiday brk_holiday_pkey; Type: CONSTRAINT; Schema: public; Owner: admin
--

ALTER TABLE ONLY public.brk_holiday
    ADD CONSTRAINT brk_holiday_pkey PRIMARY KEY (uuid);


--
-- Name: brk_installment brk_installment_pkey; Type: CONSTRAINT; Schema: public; Owner: admin
--

ALTER TABLE ONLY public.brk_installment
    ADD CONSTRAINT brk_installment_pkey PRIMARY KEY (uuid);


--
-- Name: brk_invoice brk_invoice_invoice_id_key; Type: CONSTRAINT; Schema: public; Owner: admin
--

ALTER TABLE ONLY public.brk_invoice
    ADD CONSTRAINT brk_invoice_invoice_id_key UNIQUE (invoice_id);


--
-- Name: brk_invoice brk_invoice_pkey; Type: CONSTRAINT; Schema: public; Owner: admin
--

ALTER TABLE ONLY public.brk_invoice
    ADD CONSTRAINT brk_invoice_pkey PRIMARY KEY (uuid);


--
-- Name: brk_order brk_order_pkey; Type: CONSTRAINT; Schema: public; Owner: admin
--

ALTER TABLE ONLY public.brk_order
    ADD CONSTRAINT brk_order_pkey PRIMARY KEY (uuid);


--
-- Name: brk_package brk_package_pkey; Type: CONSTRAINT; Schema: public; Owner: admin
--

ALTER TABLE ONLY public.brk_package
    ADD CONSTRAINT brk_package_pkey PRIMARY KEY (uuid);


--
-- Name: brk_store_history brk_store_history_pkey; Type: CONSTRAINT; Schema: public; Owner: admin
--

ALTER TABLE ONLY public.brk_store_history
    ADD CONSTRAINT brk_store_history_pkey PRIMARY KEY (uuid);


--
-- Name: brk_store brk_store_pkey; Type: CONSTRAINT; Schema: public; Owner: admin
--

ALTER TABLE ONLY public.brk_store
    ADD CONSTRAINT brk_store_pkey PRIMARY KEY (uuid);


--
-- Name: brk_student_class_history brk_student_class_history_pkey; Type: CONSTRAINT; Schema: public; Owner: admin
--

ALTER TABLE ONLY public.brk_student_class_history
    ADD CONSTRAINT brk_student_class_history_pkey PRIMARY KEY (uuid);


--
-- Name: brk_student_debt brk_student_debt_pkey; Type: CONSTRAINT; Schema: public; Owner: admin
--

ALTER TABLE ONLY public.brk_student_debt
    ADD CONSTRAINT brk_student_debt_pkey PRIMARY KEY (uuid);


--
-- Name: brk_student brk_student_pkey; Type: CONSTRAINT; Schema: public; Owner: admin
--

ALTER TABLE ONLY public.brk_student
    ADD CONSTRAINT brk_student_pkey PRIMARY KEY (uuid);


--
-- Name: brk_student_schedule brk_student_schedule_pkey; Type: CONSTRAINT; Schema: public; Owner: admin
--

ALTER TABLE ONLY public.brk_student_schedule
    ADD CONSTRAINT brk_student_schedule_pkey PRIMARY KEY (uuid);


--
-- Name: brk_teacher brk_teacher_pkey; Type: CONSTRAINT; Schema: public; Owner: admin
--

ALTER TABLE ONLY public.brk_teacher
    ADD CONSTRAINT brk_teacher_pkey PRIMARY KEY (uuid);


--
-- Name: brk_user brk_user_pkey; Type: CONSTRAINT; Schema: public; Owner: admin
--

ALTER TABLE ONLY public.brk_user
    ADD CONSTRAINT brk_user_pkey PRIMARY KEY (uuid);


--
-- Name: flyway_schema_history flyway_schema_history_pk; Type: CONSTRAINT; Schema: public; Owner: admin
--

ALTER TABLE ONLY public.flyway_schema_history
    ADD CONSTRAINT flyway_schema_history_pk PRIMARY KEY (installed_rank);


--
-- Name: flyway_schema_history_s_idx; Type: INDEX; Schema: public; Owner: admin
--

CREATE INDEX flyway_schema_history_s_idx ON public.flyway_schema_history USING btree (success);


--
-- Name: brk_class class_branch_fk; Type: FK CONSTRAINT; Schema: public; Owner: admin
--

ALTER TABLE ONLY public.brk_class
    ADD CONSTRAINT class_branch_fk FOREIGN KEY (branch_uuid) REFERENCES public.brk_branch(uuid);


--
-- Name: brk_class class_course_fk; Type: FK CONSTRAINT; Schema: public; Owner: admin
--

ALTER TABLE ONLY public.brk_class
    ADD CONSTRAINT class_course_fk FOREIGN KEY (course_uuid) REFERENCES public.brk_course(uuid);


--
-- Name: brk_class_schedule_history class_history_class_schedule_fk; Type: FK CONSTRAINT; Schema: public; Owner: admin
--

ALTER TABLE ONLY public.brk_class_schedule_history
    ADD CONSTRAINT class_history_class_schedule_fk FOREIGN KEY (class_schedule_uuid) REFERENCES public.brk_class_schedule(uuid);


--
-- Name: brk_class_schedule_history class_history_student_fk; Type: FK CONSTRAINT; Schema: public; Owner: admin
--

ALTER TABLE ONLY public.brk_class_schedule_history
    ADD CONSTRAINT class_history_student_fk FOREIGN KEY (student_uuid) REFERENCES public.brk_student(uuid);


--
-- Name: brk_class_schedule_history class_history_student_schedule_fk; Type: FK CONSTRAINT; Schema: public; Owner: admin
--

ALTER TABLE ONLY public.brk_class_schedule_history
    ADD CONSTRAINT class_history_student_schedule_fk FOREIGN KEY (student_schedule_uuid) REFERENCES public.brk_student_schedule(uuid);


--
-- Name: brk_class_schedule class_schedule_class_fk; Type: FK CONSTRAINT; Schema: public; Owner: admin
--

ALTER TABLE ONLY public.brk_class_schedule
    ADD CONSTRAINT class_schedule_class_fk FOREIGN KEY (class_uuid) REFERENCES public.brk_class(uuid);


--
-- Name: brk_class_schedule class_schedule_classroom_fk; Type: FK CONSTRAINT; Schema: public; Owner: admin
--

ALTER TABLE ONLY public.brk_class_schedule
    ADD CONSTRAINT class_schedule_classroom_fk FOREIGN KEY (classroom_uuid) REFERENCES public.brk_classroom(uuid);


--
-- Name: brk_class_schedule class_schedule_teacher_fk; Type: FK CONSTRAINT; Schema: public; Owner: admin
--

ALTER TABLE ONLY public.brk_class_schedule
    ADD CONSTRAINT class_schedule_teacher_fk FOREIGN KEY (teacher_uuid) REFERENCES public.brk_teacher(uuid);


--
-- Name: brk_classroom classroom_branch_fk; Type: FK CONSTRAINT; Schema: public; Owner: admin
--

ALTER TABLE ONLY public.brk_classroom
    ADD CONSTRAINT classroom_branch_fk FOREIGN KEY (branch_uuid) REFERENCES public.brk_branch(uuid);


--
-- Name: brk_course course_branch_fk; Type: FK CONSTRAINT; Schema: public; Owner: admin
--

ALTER TABLE ONLY public.brk_course
    ADD CONSTRAINT course_branch_fk FOREIGN KEY (branch_uuid) REFERENCES public.brk_branch(uuid);


--
-- Name: brk_installment installment_invoice_fk; Type: FK CONSTRAINT; Schema: public; Owner: admin
--

ALTER TABLE ONLY public.brk_installment
    ADD CONSTRAINT installment_invoice_fk FOREIGN KEY (invoice_uuid) REFERENCES public.brk_invoice(uuid);


--
-- Name: brk_invoice invoice_branch_fk; Type: FK CONSTRAINT; Schema: public; Owner: admin
--

ALTER TABLE ONLY public.brk_invoice
    ADD CONSTRAINT invoice_branch_fk FOREIGN KEY (branch_uuid) REFERENCES public.brk_branch(uuid);


--
-- Name: brk_invoice invoice_student_fk; Type: FK CONSTRAINT; Schema: public; Owner: admin
--

ALTER TABLE ONLY public.brk_invoice
    ADD CONSTRAINT invoice_student_fk FOREIGN KEY (student_uuid) REFERENCES public.brk_student(uuid);


--
-- Name: brk_order order_invoice_fk; Type: FK CONSTRAINT; Schema: public; Owner: admin
--

ALTER TABLE ONLY public.brk_order
    ADD CONSTRAINT order_invoice_fk FOREIGN KEY (invoice_uuid) REFERENCES public.brk_invoice(uuid);


--
-- Name: brk_package package_branch_fk; Type: FK CONSTRAINT; Schema: public; Owner: admin
--

ALTER TABLE ONLY public.brk_package
    ADD CONSTRAINT package_branch_fk FOREIGN KEY (branch_uuid) REFERENCES public.brk_branch(uuid);


--
-- Name: brk_store_history store_history_store_fk; Type: FK CONSTRAINT; Schema: public; Owner: admin
--

ALTER TABLE ONLY public.brk_store_history
    ADD CONSTRAINT store_history_store_fk FOREIGN KEY (store_uuid) REFERENCES public.brk_store(uuid);


--
-- Name: brk_student student_branch_fk; Type: FK CONSTRAINT; Schema: public; Owner: admin
--

ALTER TABLE ONLY public.brk_student
    ADD CONSTRAINT student_branch_fk FOREIGN KEY (branch_uuid) REFERENCES public.brk_branch(uuid);


--
-- Name: brk_student_class_history student_class_class_fk; Type: FK CONSTRAINT; Schema: public; Owner: admin
--

ALTER TABLE ONLY public.brk_student_class_history
    ADD CONSTRAINT student_class_class_fk FOREIGN KEY (class_uuid) REFERENCES public.brk_class(uuid);


--
-- Name: brk_student_class_history student_class_student_fk; Type: FK CONSTRAINT; Schema: public; Owner: admin
--

ALTER TABLE ONLY public.brk_student_class_history
    ADD CONSTRAINT student_class_student_fk FOREIGN KEY (student_uuid) REFERENCES public.brk_student(uuid);


--
-- Name: brk_student_schedule student_schedule_class_schedule_fk; Type: FK CONSTRAINT; Schema: public; Owner: admin
--

ALTER TABLE ONLY public.brk_student_schedule
    ADD CONSTRAINT student_schedule_class_schedule_fk FOREIGN KEY (class_schedule_uuid) REFERENCES public.brk_class_schedule(uuid);


--
-- Name: brk_student_schedule student_schedule_classroom_fk; Type: FK CONSTRAINT; Schema: public; Owner: admin
--

ALTER TABLE ONLY public.brk_student_schedule
    ADD CONSTRAINT student_schedule_classroom_fk FOREIGN KEY (classroom_uuid) REFERENCES public.brk_classroom(uuid);


--
-- Name: brk_student_schedule student_schedule_student_fk; Type: FK CONSTRAINT; Schema: public; Owner: admin
--

ALTER TABLE ONLY public.brk_student_schedule
    ADD CONSTRAINT student_schedule_student_fk FOREIGN KEY (student_uuid) REFERENCES public.brk_student(uuid);


--
-- Name: brk_student_schedule student_schedule_teacher_fk; Type: FK CONSTRAINT; Schema: public; Owner: admin
--

ALTER TABLE ONLY public.brk_student_schedule
    ADD CONSTRAINT student_schedule_teacher_fk FOREIGN KEY (teacher_uuid) REFERENCES public.brk_teacher(uuid);


--
-- Name: brk_teacher teacher_branch_fk; Type: FK CONSTRAINT; Schema: public; Owner: admin
--

ALTER TABLE ONLY public.brk_teacher
    ADD CONSTRAINT teacher_branch_fk FOREIGN KEY (branch_uuid) REFERENCES public.brk_branch(uuid);


--
-- PostgreSQL database dump complete
--

