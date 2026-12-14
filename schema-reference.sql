--
-- PostgreSQL database dump
--

\restrict ugHBdaQXB7RomgVVoPwWkfe8BanGnGjVOCyc2zjQQR3baGuEg6eAV92uKziX7Aw

-- Dumped from database version 16.16 (Homebrew)
-- Dumped by pg_dump version 16.16 (Homebrew)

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

--
-- Name: file_approval_status; Type: TYPE; Schema: public; Owner: -
--

CREATE TYPE public.file_approval_status AS ENUM (
    'pending',
    'approved',
    'changes_requested'
);


--
-- Name: invite_status; Type: TYPE; Schema: public; Owner: -
--

CREATE TYPE public.invite_status AS ENUM (
    'pending',
    'accepted',
    'revoked',
    'expired'
);


--
-- Name: membership_role; Type: TYPE; Schema: public; Owner: -
--

CREATE TYPE public.membership_role AS ENUM (
    'agency_admin',
    'agency_member',
    'client_user'
);


--
-- Name: task_priority; Type: TYPE; Schema: public; Owner: -
--

CREATE TYPE public.task_priority AS ENUM (
    'low',
    'medium',
    'high',
    'urgent'
);


--
-- Name: task_status; Type: TYPE; Schema: public; Owner: -
--

CREATE TYPE public.task_status AS ENUM (
    'todo',
    'in_progress',
    'in_review',
    'done'
);


SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- Name: agencies; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.agencies (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    name character varying(200) NOT NULL,
    slug character varying(100) NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL
);


--
-- Name: alembic_version; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.alembic_version (
    version_num character varying(32) NOT NULL
);


--
-- Name: client_contacts; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.client_contacts (
    client_id uuid NOT NULL,
    user_id uuid NOT NULL,
    title character varying(120),
    is_primary boolean DEFAULT false NOT NULL,
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    agency_id uuid NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL
);

ALTER TABLE ONLY public.client_contacts FORCE ROW LEVEL SECURITY;


--
-- Name: clients; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.clients (
    name character varying(200) NOT NULL,
    billing_email character varying(320),
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    agency_id uuid NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL
);

ALTER TABLE ONLY public.clients FORCE ROW LEVEL SECURITY;


--
-- Name: comments; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.comments (
    task_id uuid NOT NULL,
    author_user_id uuid NOT NULL,
    body text NOT NULL,
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    agency_id uuid NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL
);

ALTER TABLE ONLY public.comments FORCE ROW LEVEL SECURITY;


--
-- Name: files; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.files (
    project_id uuid,
    task_id uuid,
    uploaded_by_user_id uuid NOT NULL,
    filename character varying(255) NOT NULL,
    storage_key character varying(512) NOT NULL,
    content_type character varying(255),
    size_bytes bigint NOT NULL,
    approval_status public.file_approval_status DEFAULT 'pending'::public.file_approval_status NOT NULL,
    is_client_visible boolean DEFAULT false NOT NULL,
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    agency_id uuid NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL
);

ALTER TABLE ONLY public.files FORCE ROW LEVEL SECURITY;


--
-- Name: invites; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.invites (
    email character varying(320) NOT NULL,
    role public.membership_role DEFAULT 'agency_member'::public.membership_role NOT NULL,
    status public.invite_status DEFAULT 'pending'::public.invite_status NOT NULL,
    client_id uuid,
    invited_by_user_id uuid NOT NULL,
    token_hash character varying(255) NOT NULL,
    expires_at timestamp with time zone NOT NULL,
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    agency_id uuid NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL
);

ALTER TABLE ONLY public.invites FORCE ROW LEVEL SECURITY;


--
-- Name: memberships; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.memberships (
    user_id uuid NOT NULL,
    role public.membership_role DEFAULT 'agency_member'::public.membership_role NOT NULL,
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    agency_id uuid NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL
);

ALTER TABLE ONLY public.memberships FORCE ROW LEVEL SECURITY;


--
-- Name: project_members; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.project_members (
    project_id uuid NOT NULL,
    user_id uuid NOT NULL,
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    agency_id uuid NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL
);

ALTER TABLE ONLY public.project_members FORCE ROW LEVEL SECURITY;


--
-- Name: projects; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.projects (
    client_id uuid,
    name character varying(200) NOT NULL,
    description text,
    status character varying(30) DEFAULT 'active'::character varying NOT NULL,
    starts_at timestamp with time zone,
    due_at timestamp with time zone,
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    agency_id uuid NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL
);

ALTER TABLE ONLY public.projects FORCE ROW LEVEL SECURITY;


--
-- Name: tasks; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.tasks (
    project_id uuid NOT NULL,
    assignee_user_id uuid,
    title character varying(240) NOT NULL,
    description text,
    status public.task_status DEFAULT 'todo'::public.task_status NOT NULL,
    priority public.task_priority DEFAULT 'medium'::public.task_priority NOT NULL,
    is_client_visible boolean DEFAULT true NOT NULL,
    due_at timestamp with time zone,
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    agency_id uuid NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL
);

ALTER TABLE ONLY public.tasks FORCE ROW LEVEL SECURITY;


--
-- Name: time_entries; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.time_entries (
    task_id uuid NOT NULL,
    user_id uuid NOT NULL,
    minutes integer NOT NULL,
    note text,
    logged_at timestamp with time zone DEFAULT now() NOT NULL,
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    agency_id uuid NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL,
    CONSTRAINT ck_time_entries_minutes_positive CHECK ((minutes > 0))
);

ALTER TABLE ONLY public.time_entries FORCE ROW LEVEL SECURITY;


--
-- Name: users; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.users (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    email character varying(320) NOT NULL,
    password_hash character varying(255) NOT NULL,
    full_name character varying(200) NOT NULL,
    is_active boolean DEFAULT true NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL
);


--
-- Name: agencies agencies_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.agencies
    ADD CONSTRAINT agencies_pkey PRIMARY KEY (id);


--
-- Name: agencies agencies_slug_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.agencies
    ADD CONSTRAINT agencies_slug_key UNIQUE (slug);


--
-- Name: alembic_version alembic_version_pkc; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.alembic_version
    ADD CONSTRAINT alembic_version_pkc PRIMARY KEY (version_num);


--
-- Name: client_contacts client_contacts_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.client_contacts
    ADD CONSTRAINT client_contacts_pkey PRIMARY KEY (id);


--
-- Name: clients clients_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.clients
    ADD CONSTRAINT clients_pkey PRIMARY KEY (id);


--
-- Name: comments comments_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.comments
    ADD CONSTRAINT comments_pkey PRIMARY KEY (id);


--
-- Name: files files_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.files
    ADD CONSTRAINT files_pkey PRIMARY KEY (id);


--
-- Name: invites invites_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.invites
    ADD CONSTRAINT invites_pkey PRIMARY KEY (id);


--
-- Name: invites invites_token_hash_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.invites
    ADD CONSTRAINT invites_token_hash_key UNIQUE (token_hash);


--
-- Name: memberships memberships_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.memberships
    ADD CONSTRAINT memberships_pkey PRIMARY KEY (id);


--
-- Name: project_members project_members_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.project_members
    ADD CONSTRAINT project_members_pkey PRIMARY KEY (id);


--
-- Name: projects projects_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.projects
    ADD CONSTRAINT projects_pkey PRIMARY KEY (id);


--
-- Name: tasks tasks_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tasks
    ADD CONSTRAINT tasks_pkey PRIMARY KEY (id);


--
-- Name: time_entries time_entries_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.time_entries
    ADD CONSTRAINT time_entries_pkey PRIMARY KEY (id);


--
-- Name: client_contacts uq_client_contacts_agency_client_user; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.client_contacts
    ADD CONSTRAINT uq_client_contacts_agency_client_user UNIQUE (agency_id, client_id, user_id);


--
-- Name: client_contacts uq_client_contacts_agency_id_id; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.client_contacts
    ADD CONSTRAINT uq_client_contacts_agency_id_id UNIQUE (agency_id, id);


--
-- Name: client_contacts uq_client_contacts_agency_user; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.client_contacts
    ADD CONSTRAINT uq_client_contacts_agency_user UNIQUE (agency_id, user_id);


--
-- Name: clients uq_clients_agency_id_id; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.clients
    ADD CONSTRAINT uq_clients_agency_id_id UNIQUE (agency_id, id);


--
-- Name: comments uq_comments_agency_id_id; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.comments
    ADD CONSTRAINT uq_comments_agency_id_id UNIQUE (agency_id, id);


--
-- Name: files uq_files_agency_id_id; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.files
    ADD CONSTRAINT uq_files_agency_id_id UNIQUE (agency_id, id);


--
-- Name: invites uq_invites_agency_id_id; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.invites
    ADD CONSTRAINT uq_invites_agency_id_id UNIQUE (agency_id, id);


--
-- Name: memberships uq_memberships_agency_id_id; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.memberships
    ADD CONSTRAINT uq_memberships_agency_id_id UNIQUE (agency_id, id);


--
-- Name: memberships uq_memberships_agency_id_user_id; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.memberships
    ADD CONSTRAINT uq_memberships_agency_id_user_id UNIQUE (agency_id, user_id);


--
-- Name: memberships uq_memberships_user_id_agency_id; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.memberships
    ADD CONSTRAINT uq_memberships_user_id_agency_id UNIQUE (user_id, agency_id);


--
-- Name: project_members uq_project_members_agency_id_id; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.project_members
    ADD CONSTRAINT uq_project_members_agency_id_id UNIQUE (agency_id, id);


--
-- Name: project_members uq_project_members_agency_project_user; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.project_members
    ADD CONSTRAINT uq_project_members_agency_project_user UNIQUE (agency_id, project_id, user_id);


--
-- Name: projects uq_projects_agency_id_id; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.projects
    ADD CONSTRAINT uq_projects_agency_id_id UNIQUE (agency_id, id);


--
-- Name: tasks uq_tasks_agency_id_id; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tasks
    ADD CONSTRAINT uq_tasks_agency_id_id UNIQUE (agency_id, id);


--
-- Name: time_entries uq_time_entries_agency_id_id; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.time_entries
    ADD CONSTRAINT uq_time_entries_agency_id_id UNIQUE (agency_id, id);


--
-- Name: users users_email_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT users_email_key UNIQUE (email);


--
-- Name: users users_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.users
    ADD CONSTRAINT users_pkey PRIMARY KEY (id);


--
-- Name: ix_client_contacts_agency_client; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX ix_client_contacts_agency_client ON public.client_contacts USING btree (agency_id, client_id);


--
-- Name: ix_comments_agency_task; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX ix_comments_agency_task ON public.comments USING btree (agency_id, task_id);


--
-- Name: ix_files_agency_task; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX ix_files_agency_task ON public.files USING btree (agency_id, task_id);


--
-- Name: ix_project_members_agency_project; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX ix_project_members_agency_project ON public.project_members USING btree (agency_id, project_id);


--
-- Name: ix_tasks_agency_assignee; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX ix_tasks_agency_assignee ON public.tasks USING btree (agency_id, assignee_user_id);


--
-- Name: ix_tasks_agency_project; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX ix_tasks_agency_project ON public.tasks USING btree (agency_id, project_id);


--
-- Name: ix_time_entries_agency_task; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX ix_time_entries_agency_task ON public.time_entries USING btree (agency_id, task_id);


--
-- Name: uq_invites_pending_email_client; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX uq_invites_pending_email_client ON public.invites USING btree (agency_id, email, COALESCE(client_id, '00000000-0000-0000-0000-000000000000'::uuid)) WHERE (status = 'pending'::public.invite_status);


--
-- Name: client_contacts client_contacts_agency_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.client_contacts
    ADD CONSTRAINT client_contacts_agency_id_fkey FOREIGN KEY (agency_id) REFERENCES public.agencies(id) ON DELETE CASCADE;


--
-- Name: client_contacts client_contacts_user_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.client_contacts
    ADD CONSTRAINT client_contacts_user_id_fkey FOREIGN KEY (user_id) REFERENCES public.users(id) ON DELETE CASCADE;


--
-- Name: clients clients_agency_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.clients
    ADD CONSTRAINT clients_agency_id_fkey FOREIGN KEY (agency_id) REFERENCES public.agencies(id) ON DELETE CASCADE;


--
-- Name: comments comments_agency_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.comments
    ADD CONSTRAINT comments_agency_id_fkey FOREIGN KEY (agency_id) REFERENCES public.agencies(id) ON DELETE CASCADE;


--
-- Name: files files_agency_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.files
    ADD CONSTRAINT files_agency_id_fkey FOREIGN KEY (agency_id) REFERENCES public.agencies(id) ON DELETE CASCADE;


--
-- Name: client_contacts fk_client_contacts_agency_client; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.client_contacts
    ADD CONSTRAINT fk_client_contacts_agency_client FOREIGN KEY (agency_id, client_id) REFERENCES public.clients(agency_id, id) ON DELETE CASCADE;


--
-- Name: comments fk_comments_agency_author_membership; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.comments
    ADD CONSTRAINT fk_comments_agency_author_membership FOREIGN KEY (agency_id, author_user_id) REFERENCES public.memberships(agency_id, user_id);


--
-- Name: comments fk_comments_agency_task; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.comments
    ADD CONSTRAINT fk_comments_agency_task FOREIGN KEY (agency_id, task_id) REFERENCES public.tasks(agency_id, id) ON DELETE CASCADE;


--
-- Name: files fk_files_agency_project; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.files
    ADD CONSTRAINT fk_files_agency_project FOREIGN KEY (agency_id, project_id) REFERENCES public.projects(agency_id, id);


--
-- Name: files fk_files_agency_task; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.files
    ADD CONSTRAINT fk_files_agency_task FOREIGN KEY (agency_id, task_id) REFERENCES public.tasks(agency_id, id);


--
-- Name: files fk_files_agency_uploader_membership; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.files
    ADD CONSTRAINT fk_files_agency_uploader_membership FOREIGN KEY (agency_id, uploaded_by_user_id) REFERENCES public.memberships(agency_id, user_id);


--
-- Name: invites fk_invites_agency_client; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.invites
    ADD CONSTRAINT fk_invites_agency_client FOREIGN KEY (agency_id, client_id) REFERENCES public.clients(agency_id, id);


--
-- Name: invites fk_invites_agency_inviter_membership; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.invites
    ADD CONSTRAINT fk_invites_agency_inviter_membership FOREIGN KEY (agency_id, invited_by_user_id) REFERENCES public.memberships(agency_id, user_id);


--
-- Name: project_members fk_project_members_agency_membership; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.project_members
    ADD CONSTRAINT fk_project_members_agency_membership FOREIGN KEY (agency_id, user_id) REFERENCES public.memberships(agency_id, user_id) ON DELETE CASCADE;


--
-- Name: project_members fk_project_members_agency_project; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.project_members
    ADD CONSTRAINT fk_project_members_agency_project FOREIGN KEY (agency_id, project_id) REFERENCES public.projects(agency_id, id) ON DELETE CASCADE;


--
-- Name: projects fk_projects_agency_client; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.projects
    ADD CONSTRAINT fk_projects_agency_client FOREIGN KEY (agency_id, client_id) REFERENCES public.clients(agency_id, id);


--
-- Name: tasks fk_tasks_agency_assignee_membership; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tasks
    ADD CONSTRAINT fk_tasks_agency_assignee_membership FOREIGN KEY (agency_id, assignee_user_id) REFERENCES public.memberships(agency_id, user_id);


--
-- Name: tasks fk_tasks_agency_project; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tasks
    ADD CONSTRAINT fk_tasks_agency_project FOREIGN KEY (agency_id, project_id) REFERENCES public.projects(agency_id, id) ON DELETE CASCADE;


--
-- Name: time_entries fk_time_entries_agency_membership; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.time_entries
    ADD CONSTRAINT fk_time_entries_agency_membership FOREIGN KEY (agency_id, user_id) REFERENCES public.memberships(agency_id, user_id);


--
-- Name: time_entries fk_time_entries_agency_task; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.time_entries
    ADD CONSTRAINT fk_time_entries_agency_task FOREIGN KEY (agency_id, task_id) REFERENCES public.tasks(agency_id, id) ON DELETE CASCADE;


--
-- Name: invites invites_agency_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.invites
    ADD CONSTRAINT invites_agency_id_fkey FOREIGN KEY (agency_id) REFERENCES public.agencies(id) ON DELETE CASCADE;


--
-- Name: memberships memberships_agency_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.memberships
    ADD CONSTRAINT memberships_agency_id_fkey FOREIGN KEY (agency_id) REFERENCES public.agencies(id) ON DELETE CASCADE;


--
-- Name: memberships memberships_user_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.memberships
    ADD CONSTRAINT memberships_user_id_fkey FOREIGN KEY (user_id) REFERENCES public.users(id) ON DELETE CASCADE;


--
-- Name: project_members project_members_agency_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.project_members
    ADD CONSTRAINT project_members_agency_id_fkey FOREIGN KEY (agency_id) REFERENCES public.agencies(id) ON DELETE CASCADE;


--
-- Name: projects projects_agency_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.projects
    ADD CONSTRAINT projects_agency_id_fkey FOREIGN KEY (agency_id) REFERENCES public.agencies(id) ON DELETE CASCADE;


--
-- Name: tasks tasks_agency_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tasks
    ADD CONSTRAINT tasks_agency_id_fkey FOREIGN KEY (agency_id) REFERENCES public.agencies(id) ON DELETE CASCADE;


--
-- Name: time_entries time_entries_agency_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.time_entries
    ADD CONSTRAINT time_entries_agency_id_fkey FOREIGN KEY (agency_id) REFERENCES public.agencies(id) ON DELETE CASCADE;


--
-- Name: client_contacts agency_isolation; Type: POLICY; Schema: public; Owner: -
--

CREATE POLICY agency_isolation ON public.client_contacts TO agencydesk_app USING ((agency_id = (NULLIF(current_setting('app.agency_id'::text, true), ''::text))::uuid)) WITH CHECK ((agency_id = (NULLIF(current_setting('app.agency_id'::text, true), ''::text))::uuid));


--
-- Name: clients agency_isolation; Type: POLICY; Schema: public; Owner: -
--

CREATE POLICY agency_isolation ON public.clients TO agencydesk_app USING ((agency_id = (NULLIF(current_setting('app.agency_id'::text, true), ''::text))::uuid)) WITH CHECK ((agency_id = (NULLIF(current_setting('app.agency_id'::text, true), ''::text))::uuid));


--
-- Name: comments agency_isolation; Type: POLICY; Schema: public; Owner: -
--

CREATE POLICY agency_isolation ON public.comments TO agencydesk_app USING ((agency_id = (NULLIF(current_setting('app.agency_id'::text, true), ''::text))::uuid)) WITH CHECK ((agency_id = (NULLIF(current_setting('app.agency_id'::text, true), ''::text))::uuid));


--
-- Name: files agency_isolation; Type: POLICY; Schema: public; Owner: -
--

CREATE POLICY agency_isolation ON public.files TO agencydesk_app USING ((agency_id = (NULLIF(current_setting('app.agency_id'::text, true), ''::text))::uuid)) WITH CHECK ((agency_id = (NULLIF(current_setting('app.agency_id'::text, true), ''::text))::uuid));


--
-- Name: invites agency_isolation; Type: POLICY; Schema: public; Owner: -
--

CREATE POLICY agency_isolation ON public.invites TO agencydesk_app USING ((agency_id = (NULLIF(current_setting('app.agency_id'::text, true), ''::text))::uuid)) WITH CHECK ((agency_id = (NULLIF(current_setting('app.agency_id'::text, true), ''::text))::uuid));


--
-- Name: memberships agency_isolation; Type: POLICY; Schema: public; Owner: -
--

CREATE POLICY agency_isolation ON public.memberships TO agencydesk_app USING ((agency_id = (NULLIF(current_setting('app.agency_id'::text, true), ''::text))::uuid)) WITH CHECK ((agency_id = (NULLIF(current_setting('app.agency_id'::text, true), ''::text))::uuid));


--
-- Name: project_members agency_isolation; Type: POLICY; Schema: public; Owner: -
--

CREATE POLICY agency_isolation ON public.project_members TO agencydesk_app USING ((agency_id = (NULLIF(current_setting('app.agency_id'::text, true), ''::text))::uuid)) WITH CHECK ((agency_id = (NULLIF(current_setting('app.agency_id'::text, true), ''::text))::uuid));


--
-- Name: projects agency_isolation; Type: POLICY; Schema: public; Owner: -
--

CREATE POLICY agency_isolation ON public.projects TO agencydesk_app USING ((agency_id = (NULLIF(current_setting('app.agency_id'::text, true), ''::text))::uuid)) WITH CHECK ((agency_id = (NULLIF(current_setting('app.agency_id'::text, true), ''::text))::uuid));


--
-- Name: tasks agency_isolation; Type: POLICY; Schema: public; Owner: -
--

CREATE POLICY agency_isolation ON public.tasks TO agencydesk_app USING ((agency_id = (NULLIF(current_setting('app.agency_id'::text, true), ''::text))::uuid)) WITH CHECK ((agency_id = (NULLIF(current_setting('app.agency_id'::text, true), ''::text))::uuid));


--
-- Name: time_entries agency_isolation; Type: POLICY; Schema: public; Owner: -
--

CREATE POLICY agency_isolation ON public.time_entries TO agencydesk_app USING ((agency_id = (NULLIF(current_setting('app.agency_id'::text, true), ''::text))::uuid)) WITH CHECK ((agency_id = (NULLIF(current_setting('app.agency_id'::text, true), ''::text))::uuid));


--
-- Name: client_contacts; Type: ROW SECURITY; Schema: public; Owner: -
--

ALTER TABLE public.client_contacts ENABLE ROW LEVEL SECURITY;

--
-- Name: clients; Type: ROW SECURITY; Schema: public; Owner: -
--

ALTER TABLE public.clients ENABLE ROW LEVEL SECURITY;

--
-- Name: comments; Type: ROW SECURITY; Schema: public; Owner: -
--

ALTER TABLE public.comments ENABLE ROW LEVEL SECURITY;

--
-- Name: files; Type: ROW SECURITY; Schema: public; Owner: -
--

ALTER TABLE public.files ENABLE ROW LEVEL SECURITY;

--
-- Name: invites; Type: ROW SECURITY; Schema: public; Owner: -
--

ALTER TABLE public.invites ENABLE ROW LEVEL SECURITY;

--
-- Name: memberships; Type: ROW SECURITY; Schema: public; Owner: -
--

ALTER TABLE public.memberships ENABLE ROW LEVEL SECURITY;

--
-- Name: project_members; Type: ROW SECURITY; Schema: public; Owner: -
--

ALTER TABLE public.project_members ENABLE ROW LEVEL SECURITY;

--
-- Name: projects; Type: ROW SECURITY; Schema: public; Owner: -
--

ALTER TABLE public.projects ENABLE ROW LEVEL SECURITY;

--
-- Name: tasks; Type: ROW SECURITY; Schema: public; Owner: -
--

ALTER TABLE public.tasks ENABLE ROW LEVEL SECURITY;

--
-- Name: time_entries; Type: ROW SECURITY; Schema: public; Owner: -
--

ALTER TABLE public.time_entries ENABLE ROW LEVEL SECURITY;

--
-- PostgreSQL database dump complete
--

\unrestrict ugHBdaQXB7RomgVVoPwWkfe8BanGnGjVOCyc2zjQQR3baGuEg6eAV92uKziX7Aw

