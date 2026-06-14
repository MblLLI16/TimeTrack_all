--
-- PostgreSQL database dump
--

-- Dumped from database version 17.2 (Debian 17.2-1.pgdg120+1)
-- Dumped by pg_dump version 17.2 (Debian 17.2-1.pgdg120+1)

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET transaction_timeout = 0;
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
-- Name: accept_code; Type: TABLE; Schema: public; Owner: root
--

CREATE TABLE public.accept_code (
    id bigint NOT NULL,
    code character varying(255),
    create_time timestamp(6) with time zone,
    user_id uuid
);


ALTER TABLE public.accept_code OWNER TO root;

--
-- Name: accept_code_id_seq; Type: SEQUENCE; Schema: public; Owner: root
--

CREATE SEQUENCE public.accept_code_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.accept_code_id_seq OWNER TO root;

--
-- Name: accept_code_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: root
--

ALTER SEQUENCE public.accept_code_id_seq OWNED BY public.accept_code.id;


--
-- Name: achievement; Type: TABLE; Schema: public; Owner: root
--

CREATE TABLE public.achievement (
    id uuid NOT NULL,
    achievement_type character varying(255),
    create_time timestamp(6) with time zone,
    description character varying(255),
    duration bigint,
    name character varying(255),
    reward_diamonds integer,
    CONSTRAINT achievement_achievement_type_check CHECK (((achievement_type)::text = ANY ((ARRAY['TARGET_ACTIVITY'::character varying, 'TARGET_CATEGORY'::character varying])::text[])))
);


ALTER TABLE public.achievement OWNER TO root;

--
-- Name: achievement_user; Type: TABLE; Schema: public; Owner: root
--

CREATE TABLE public.achievement_user (
    id bigint NOT NULL,
    achievement_duration bigint,
    received boolean,
    reward_diamonds integer,
    "time" timestamp(6) with time zone,
    user_duration bigint,
    achievement_id uuid,
    user_id uuid
);


ALTER TABLE public.achievement_user OWNER TO root;

--
-- Name: achievement_user_id_seq; Type: SEQUENCE; Schema: public; Owner: root
--

CREATE SEQUENCE public.achievement_user_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.achievement_user_id_seq OWNER TO root;

--
-- Name: achievement_user_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: root
--

ALTER SEQUENCE public.achievement_user_id_seq OWNED BY public.achievement_user.id;


--
-- Name: activity; Type: TABLE; Schema: public; Owner: root
--

CREATE TABLE public.activity (
    id bigint NOT NULL,
    activity_category character varying(255),
    activity_type character varying(255),
    app_name character varying(255),
    confirmed boolean,
    "time" timestamp(6) with time zone,
    url character varying(255),
    CONSTRAINT activity_activity_category_check CHECK (((activity_category)::text = ANY ((ARRAY['EDUCATION'::character varying, 'ENTERTAINMENT'::character varying, 'UNDEFINED'::character varying])::text[]))),
    CONSTRAINT activity_activity_type_check CHECK (((activity_type)::text = ANY ((ARRAY['WEBSITE'::character varying, 'APPLICATION'::character varying])::text[])))
);


ALTER TABLE public.activity OWNER TO root;

--
-- Name: activity_categories; Type: TABLE; Schema: public; Owner: root
--

CREATE TABLE public.activity_categories (
    activity_id uuid NOT NULL,
    category character varying(255),
    CONSTRAINT activity_categories_category_check CHECK (((category)::text = ANY ((ARRAY['EDUCATION'::character varying, 'ENTERTAINMENT'::character varying, 'UNDEFINED'::character varying])::text[])))
);


ALTER TABLE public.activity_categories OWNER TO root;

--
-- Name: activity_id_seq; Type: SEQUENCE; Schema: public; Owner: root
--

CREATE SEQUENCE public.activity_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.activity_id_seq OWNER TO root;

--
-- Name: activity_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: root
--

ALTER SEQUENCE public.activity_id_seq OWNED BY public.activity.id;


--
-- Name: desktop_activity; Type: TABLE; Schema: public; Owner: root
--

CREATE TABLE public.desktop_activity (
    id bigint NOT NULL,
    activity_type character varying(255),
    duration bigint,
    end_time timestamp(6) with time zone,
    start_time timestamp(6) with time zone,
    title character varying(255),
    activity_id bigint,
    user_id uuid,
    CONSTRAINT desktop_activity_activity_type_check CHECK (((activity_type)::text = ANY ((ARRAY['WEBSITE'::character varying, 'APPLICATION'::character varying])::text[])))
);


ALTER TABLE public.desktop_activity OWNER TO root;

--
-- Name: desktop_activity_id_seq; Type: SEQUENCE; Schema: public; Owner: root
--

CREATE SEQUENCE public.desktop_activity_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.desktop_activity_id_seq OWNER TO root;

--
-- Name: desktop_activity_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: root
--

ALTER SEQUENCE public.desktop_activity_id_seq OWNED BY public.desktop_activity.id;


--
-- Name: organization; Type: TABLE; Schema: public; Owner: root
--

CREATE TABLE public.organization (
    id uuid NOT NULL,
    create_time timestamp(6) with time zone
);


ALTER TABLE public.organization OWNER TO root;

--
-- Name: user_inventory; Type: TABLE; Schema: public; Owner: root
--

CREATE TABLE public.user_inventory (
    id bigint NOT NULL,
    diamonds integer,
    freezing integer
);


ALTER TABLE public.user_inventory OWNER TO root;

--
-- Name: user_inventory_id_seq; Type: SEQUENCE; Schema: public; Owner: root
--

CREATE SEQUENCE public.user_inventory_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.user_inventory_id_seq OWNER TO root;

--
-- Name: user_inventory_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: root
--

ALTER SEQUENCE public.user_inventory_id_seq OWNED BY public.user_inventory.id;


--
-- Name: user_statistics; Type: TABLE; Schema: public; Owner: root
--

CREATE TABLE public.user_statistics (
    id bigint NOT NULL,
    duration_of_shock_mode bigint,
    freeze_status character varying(255),
    freeze_till timestamp(6) with time zone,
    last_activity timestamp(6) with time zone,
    last_shock_mode_check timestamp(6) with time zone,
    CONSTRAINT user_statistics_freeze_status_check CHECK (((freeze_status)::text = ANY ((ARRAY['ACTIVE'::character varying, 'NOT_ACTIVE'::character varying])::text[])))
);


ALTER TABLE public.user_statistics OWNER TO root;

--
-- Name: user_statistics_id_seq; Type: SEQUENCE; Schema: public; Owner: root
--

CREATE SEQUENCE public.user_statistics_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.user_statistics_id_seq OWNER TO root;

--
-- Name: user_statistics_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: root
--

ALTER SEQUENCE public.user_statistics_id_seq OWNED BY public.user_statistics.id;


--
-- Name: user_user_roles; Type: TABLE; Schema: public; Owner: root
--

CREATE TABLE public.user_user_roles (
    user_id uuid NOT NULL,
    user_role character varying(255),
    CONSTRAINT user_user_roles_user_role_check CHECK (((user_role)::text = ANY ((ARRAY['ROLE_SYSTEM_ADMIN'::character varying, 'ROLE_ORGANIZATION_ADMIN'::character varying, 'ROLE_USER'::character varying])::text[])))
);


ALTER TABLE public.user_user_roles OWNER TO root;

--
-- Name: users; Type: TABLE; Schema: public; Owner: root
--

CREATE TABLE public.users (
    id uuid NOT NULL,
    dob timestamp(6) with time zone,
    auth_id uuid NOT NULL,
    create_time timestamp(6) with time zone,
    mail character varying(255),
    middle_name character varying(255),
    name character varying(255),
    surname character varying(255),
    user_type character varying(255),
    username character varying(255),
    organization_id uuid,
    user_inventory_id bigint,
    user_statistics_id bigint,
    CONSTRAINT users_user_type_check CHECK (((user_type)::text = ANY ((ARRAY['ROLE_SYSTEM_ADMIN'::character varying, 'ROLE_ORGANIZATION_ADMIN'::character varying, 'ROLE_USER'::character varying])::text[])))
);


ALTER TABLE public.users OWNER TO root;

--
-- Name: accept_code id; Type: DEFAULT; Schema: public; Owner: root
--

ALTER TABLE ONLY public.accept_code ALTER COLUMN id SET DEFAULT nextval('public.accept_code_id_seq'::regclass);


--
-- Name: achievement_user id; Type: DEFAULT; Schema: public; Owner: root
--

ALTER TABLE ONLY public.achievement_user ALTER COLUMN id SET DEFAULT nextval('public.achievement_user_id_seq'::regclass);


--
-- Name: activity id; Type: DEFAULT; Schema: public; Owner: root
--

ALTER TABLE ONLY public.activity ALTER COLUMN id SET DEFAULT nextval('public.activity_id_seq'::regclass);


--
-- Name: desktop_activity id; Type: DEFAULT; Schema: public; Owner: root
--

ALTER TABLE ONLY public.desktop_activity ALTER COLUMN id SET DEFAULT nextval('public.desktop_activity_id_seq'::regclass);


--
-- Name: user_inventory id; Type: DEFAULT; Schema: public; Owner: root
--

ALTER TABLE ONLY public.user_inventory ALTER COLUMN id SET DEFAULT nextval('public.user_inventory_id_seq'::regclass);


--
-- Name: user_statistics id; Type: DEFAULT; Schema: public; Owner: root
--

ALTER TABLE ONLY public.user_statistics ALTER COLUMN id SET DEFAULT nextval('public.user_statistics_id_seq'::regclass);


--
-- Name: accept_code accept_code_pkey; Type: CONSTRAINT; Schema: public; Owner: root
--

ALTER TABLE ONLY public.accept_code
    ADD CONSTRAINT accept_code_pkey PRIMARY KEY (id);


--
-- Name: achievement achievement_pkey; Type: CONSTRAINT; Schema: public; Owner: root
--

ALTER TABLE ONLY public.achievement
    ADD CONSTRAINT achievement_pkey PRIMARY KEY (id);


--
-- Name: achievement_user achievement_user_pkey; Type: CONSTRAINT; Schema: public; Owner: root
--

ALTER TABLE ONLY public.achievement_user
    ADD CONSTRAINT achievement_user_pkey PRIMARY KEY (id);


--
-- Name: activity activity_pkey; Type: CONSTRAINT; Schema: public; Owner: root
--

ALTER TABLE ONLY public.activity
    ADD CONSTRAINT activity_pkey PRIMARY KEY (id);


--
-- Name: desktop_activity desktop_activity_pkey; Type: CONSTRAINT; Schema: public; Owner: root
--

ALTER TABLE ONLY public.desktop_activity
    ADD CONSTRAINT desktop_activity_pkey PRIMARY KEY (id);


--
-- Name: organization organization_pkey; Type: CONSTRAINT; Schema: public; Owner: root
--

ALTER TABLE ONLY public.organization
    ADD CONSTRAINT organization_pkey PRIMARY KEY (id);


--
-- Name: users uk_birj4rfd0p8cpjaar2j9lsxnk; Type: CONSTRAINT; Schema: public; Owner: root
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT uk_birj4rfd0p8cpjaar2j9lsxnk UNIQUE (user_inventory_id);


--
-- Name: users uk_bptc7wc5t9qe57nk56riv5hal; Type: CONSTRAINT; Schema: public; Owner: root
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT uk_bptc7wc5t9qe57nk56riv5hal UNIQUE (auth_id);


--
-- Name: users uk_jhck7kjdogc7yia7qamc89ypv; Type: CONSTRAINT; Schema: public; Owner: root
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT uk_jhck7kjdogc7yia7qamc89ypv UNIQUE (mail);


--
-- Name: users uk_mnb7rf2muf6l0m6dt30mlima4; Type: CONSTRAINT; Schema: public; Owner: root
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT uk_mnb7rf2muf6l0m6dt30mlima4 UNIQUE (user_statistics_id);


--
-- Name: users uk_r43af9ap4edm43mmtq01oddj6; Type: CONSTRAINT; Schema: public; Owner: root
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT uk_r43af9ap4edm43mmtq01oddj6 UNIQUE (username);


--
-- Name: user_inventory user_inventory_pkey; Type: CONSTRAINT; Schema: public; Owner: root
--

ALTER TABLE ONLY public.user_inventory
    ADD CONSTRAINT user_inventory_pkey PRIMARY KEY (id);


--
-- Name: user_statistics user_statistics_pkey; Type: CONSTRAINT; Schema: public; Owner: root
--

ALTER TABLE ONLY public.user_statistics
    ADD CONSTRAINT user_statistics_pkey PRIMARY KEY (id);


--
-- Name: users users_pkey; Type: CONSTRAINT; Schema: public; Owner: root
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT users_pkey PRIMARY KEY (id);


--
-- Name: achievement_user fk2iel2ukivr99i0c7ajsanbqsv; Type: FK CONSTRAINT; Schema: public; Owner: root
--

ALTER TABLE ONLY public.achievement_user
    ADD CONSTRAINT fk2iel2ukivr99i0c7ajsanbqsv FOREIGN KEY (achievement_id) REFERENCES public.achievement(id);


--
-- Name: accept_code fk3b9n9d7bwjcbiy3d1kl1x20xa; Type: FK CONSTRAINT; Schema: public; Owner: root
--

ALTER TABLE ONLY public.accept_code
    ADD CONSTRAINT fk3b9n9d7bwjcbiy3d1kl1x20xa FOREIGN KEY (user_id) REFERENCES public.users(id);


--
-- Name: users fk3c9vt5v7xli8hremjveow8bxe; Type: FK CONSTRAINT; Schema: public; Owner: root
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT fk3c9vt5v7xli8hremjveow8bxe FOREIGN KEY (user_statistics_id) REFERENCES public.user_statistics(id);


--
-- Name: desktop_activity fk56sbp3xyrrahaaq7cfateds41; Type: FK CONSTRAINT; Schema: public; Owner: root
--

ALTER TABLE ONLY public.desktop_activity
    ADD CONSTRAINT fk56sbp3xyrrahaaq7cfateds41 FOREIGN KEY (activity_id) REFERENCES public.activity(id);


--
-- Name: achievement_user fk7l3c4mjb5rdp8w74tjjt077h2; Type: FK CONSTRAINT; Schema: public; Owner: root
--

ALTER TABLE ONLY public.achievement_user
    ADD CONSTRAINT fk7l3c4mjb5rdp8w74tjjt077h2 FOREIGN KEY (user_id) REFERENCES public.users(id);


--
-- Name: users fk9q8fdenwsqjwrjfivd5ovv5k3; Type: FK CONSTRAINT; Schema: public; Owner: root
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT fk9q8fdenwsqjwrjfivd5ovv5k3 FOREIGN KEY (organization_id) REFERENCES public.organization(id);


--
-- Name: desktop_activity fkc31vt29n1xwycmgt52vpf6uu3; Type: FK CONSTRAINT; Schema: public; Owner: root
--

ALTER TABLE ONLY public.desktop_activity
    ADD CONSTRAINT fkc31vt29n1xwycmgt52vpf6uu3 FOREIGN KEY (user_id) REFERENCES public.users(id);


--
-- Name: activity_categories fkj76pk6r5p18synpbpijld3m92; Type: FK CONSTRAINT; Schema: public; Owner: root
--

ALTER TABLE ONLY public.activity_categories
    ADD CONSTRAINT fkj76pk6r5p18synpbpijld3m92 FOREIGN KEY (activity_id) REFERENCES public.achievement(id);


--
-- Name: user_user_roles fkjf1u0yxde3fbgqssn06deuwuw; Type: FK CONSTRAINT; Schema: public; Owner: root
--

ALTER TABLE ONLY public.user_user_roles
    ADD CONSTRAINT fkjf1u0yxde3fbgqssn06deuwuw FOREIGN KEY (user_id) REFERENCES public.users(id);


--
-- Name: users fkncsh60sy8nnuu93wnjby59qux; Type: FK CONSTRAINT; Schema: public; Owner: root
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT fkncsh60sy8nnuu93wnjby59qux FOREIGN KEY (user_inventory_id) REFERENCES public.user_inventory(id);


--
-- PostgreSQL database dump complete
--

