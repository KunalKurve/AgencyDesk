CREATE TYPE public.file_approval_status AS ENUM (
    'pending',
    'approved',
    'changes_requested'
);

CREATE TYPE public.invite_status AS ENUM (
    'pending',
    'accepted',
    'revoked',
    'expired'
);

CREATE TYPE public.membership_role AS ENUM (
    'agency_admin',
    'agency_member',
    'client_user'
);

CREATE TYPE public.task_priority AS ENUM (
    'low',
    'medium',
    'high',
    'urgent'
);

CREATE TYPE public.task_status AS ENUM (
    'todo',
    'in_progress',
    'in_review',
    'done'
);

CREATE TABLE public.agencies (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    name character varying(200) NOT NULL,
    slug character varying(100) NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL
);

CREATE TABLE public.client_contacts (
    client_id uuid NOT NULL,
    user_id uuid NOT NULL,
    title character varying(120),
    is_primary boolean DEFAULT false NOT NULL,
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    agency_id uuid NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL
);

CREATE TABLE public.clients (
    name character varying(200) NOT NULL,
    billing_email character varying(320),
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    agency_id uuid NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL
);

CREATE TABLE public.comments (
    task_id uuid NOT NULL,
    author_user_id uuid NOT NULL,
    body text NOT NULL,
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    agency_id uuid NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL
);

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

CREATE TABLE public.memberships (
    user_id uuid NOT NULL,
    role public.membership_role DEFAULT 'agency_member'::public.membership_role NOT NULL,
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    agency_id uuid NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL
);

CREATE TABLE public.project_members (
    project_id uuid NOT NULL,
    user_id uuid NOT NULL,
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    agency_id uuid NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL
);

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

CREATE TABLE public.users (
    id uuid DEFAULT gen_random_uuid() NOT NULL,
    email character varying(320) NOT NULL,
    password_hash character varying(255) NOT NULL,
    full_name character varying(200) NOT NULL,
    is_active boolean DEFAULT true NOT NULL,
    created_at timestamp with time zone DEFAULT now() NOT NULL
);

ALTER TABLE ONLY public.agencies
    ADD CONSTRAINT agencies_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.agencies
    ADD CONSTRAINT agencies_slug_key UNIQUE (slug);

ALTER TABLE ONLY public.client_contacts
    ADD CONSTRAINT client_contacts_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.clients
    ADD CONSTRAINT clients_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.comments
    ADD CONSTRAINT comments_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.files
    ADD CONSTRAINT files_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.invites
    ADD CONSTRAINT invites_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.invites
    ADD CONSTRAINT invites_token_hash_key UNIQUE (token_hash);

ALTER TABLE ONLY public.memberships
    ADD CONSTRAINT memberships_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.project_members
    ADD CONSTRAINT project_members_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.projects
    ADD CONSTRAINT projects_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.tasks
    ADD CONSTRAINT tasks_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.time_entries
    ADD CONSTRAINT time_entries_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.client_contacts
    ADD CONSTRAINT uq_client_contacts_agency_client_user UNIQUE (agency_id, client_id, user_id);

ALTER TABLE ONLY public.client_contacts
    ADD CONSTRAINT uq_client_contacts_agency_id_id UNIQUE (agency_id, id);

ALTER TABLE ONLY public.client_contacts
    ADD CONSTRAINT uq_client_contacts_agency_user UNIQUE (agency_id, user_id);

ALTER TABLE ONLY public.clients
    ADD CONSTRAINT uq_clients_agency_id_id UNIQUE (agency_id, id);

ALTER TABLE ONLY public.comments
    ADD CONSTRAINT uq_comments_agency_id_id UNIQUE (agency_id, id);

ALTER TABLE ONLY public.files
    ADD CONSTRAINT uq_files_agency_id_id UNIQUE (agency_id, id);

ALTER TABLE ONLY public.invites
    ADD CONSTRAINT uq_invites_agency_id_id UNIQUE (agency_id, id);

ALTER TABLE ONLY public.memberships
    ADD CONSTRAINT uq_memberships_agency_id_id UNIQUE (agency_id, id);

ALTER TABLE ONLY public.memberships
    ADD CONSTRAINT uq_memberships_agency_id_user_id UNIQUE (agency_id, user_id);

ALTER TABLE ONLY public.memberships
    ADD CONSTRAINT uq_memberships_user_id_agency_id UNIQUE (user_id, agency_id);

ALTER TABLE ONLY public.project_members
    ADD CONSTRAINT uq_project_members_agency_id_id UNIQUE (agency_id, id);

ALTER TABLE ONLY public.project_members
    ADD CONSTRAINT uq_project_members_agency_project_user UNIQUE (agency_id, project_id, user_id);

ALTER TABLE ONLY public.projects
    ADD CONSTRAINT uq_projects_agency_id_id UNIQUE (agency_id, id);

ALTER TABLE ONLY public.tasks
    ADD CONSTRAINT uq_tasks_agency_id_id UNIQUE (agency_id, id);

ALTER TABLE ONLY public.time_entries
    ADD CONSTRAINT uq_time_entries_agency_id_id UNIQUE (agency_id, id);

ALTER TABLE ONLY public.users
    ADD CONSTRAINT users_email_key UNIQUE (email);

ALTER TABLE ONLY public.users
    ADD CONSTRAINT users_pkey PRIMARY KEY (id);

CREATE INDEX ix_client_contacts_agency_client ON public.client_contacts USING btree (agency_id, client_id);

CREATE INDEX ix_comments_agency_task ON public.comments USING btree (agency_id, task_id);

CREATE INDEX ix_files_agency_task ON public.files USING btree (agency_id, task_id);

CREATE INDEX ix_project_members_agency_project ON public.project_members USING btree (agency_id, project_id);

CREATE INDEX ix_tasks_agency_assignee ON public.tasks USING btree (agency_id, assignee_user_id);

CREATE INDEX ix_tasks_agency_project ON public.tasks USING btree (agency_id, project_id);

CREATE INDEX ix_time_entries_agency_task ON public.time_entries USING btree (agency_id, task_id);

CREATE UNIQUE INDEX uq_invites_pending_email_client ON public.invites USING btree (agency_id, email, COALESCE(client_id, '00000000-0000-0000-0000-000000000000'::uuid)) WHERE (status = 'pending'::public.invite_status);

ALTER TABLE ONLY public.client_contacts
    ADD CONSTRAINT client_contacts_agency_id_fkey FOREIGN KEY (agency_id) REFERENCES public.agencies(id) ON DELETE CASCADE;

ALTER TABLE ONLY public.client_contacts
    ADD CONSTRAINT client_contacts_user_id_fkey FOREIGN KEY (user_id) REFERENCES public.users(id) ON DELETE CASCADE;

ALTER TABLE ONLY public.clients
    ADD CONSTRAINT clients_agency_id_fkey FOREIGN KEY (agency_id) REFERENCES public.agencies(id) ON DELETE CASCADE;

ALTER TABLE ONLY public.comments
    ADD CONSTRAINT comments_agency_id_fkey FOREIGN KEY (agency_id) REFERENCES public.agencies(id) ON DELETE CASCADE;

ALTER TABLE ONLY public.files
    ADD CONSTRAINT files_agency_id_fkey FOREIGN KEY (agency_id) REFERENCES public.agencies(id) ON DELETE CASCADE;

ALTER TABLE ONLY public.client_contacts
    ADD CONSTRAINT fk_client_contacts_agency_client FOREIGN KEY (agency_id, client_id) REFERENCES public.clients(agency_id, id) ON DELETE CASCADE;

ALTER TABLE ONLY public.comments
    ADD CONSTRAINT fk_comments_agency_author_membership FOREIGN KEY (agency_id, author_user_id) REFERENCES public.memberships(agency_id, user_id);

ALTER TABLE ONLY public.comments
    ADD CONSTRAINT fk_comments_agency_task FOREIGN KEY (agency_id, task_id) REFERENCES public.tasks(agency_id, id) ON DELETE CASCADE;

ALTER TABLE ONLY public.files
    ADD CONSTRAINT fk_files_agency_project FOREIGN KEY (agency_id, project_id) REFERENCES public.projects(agency_id, id);

ALTER TABLE ONLY public.files
    ADD CONSTRAINT fk_files_agency_task FOREIGN KEY (agency_id, task_id) REFERENCES public.tasks(agency_id, id);

ALTER TABLE ONLY public.files
    ADD CONSTRAINT fk_files_agency_uploader_membership FOREIGN KEY (agency_id, uploaded_by_user_id) REFERENCES public.memberships(agency_id, user_id);

ALTER TABLE ONLY public.invites
    ADD CONSTRAINT fk_invites_agency_client FOREIGN KEY (agency_id, client_id) REFERENCES public.clients(agency_id, id);

ALTER TABLE ONLY public.invites
    ADD CONSTRAINT fk_invites_agency_inviter_membership FOREIGN KEY (agency_id, invited_by_user_id) REFERENCES public.memberships(agency_id, user_id);

ALTER TABLE ONLY public.project_members
    ADD CONSTRAINT fk_project_members_agency_membership FOREIGN KEY (agency_id, user_id) REFERENCES public.memberships(agency_id, user_id) ON DELETE CASCADE;

ALTER TABLE ONLY public.project_members
    ADD CONSTRAINT fk_project_members_agency_project FOREIGN KEY (agency_id, project_id) REFERENCES public.projects(agency_id, id) ON DELETE CASCADE;

ALTER TABLE ONLY public.projects
    ADD CONSTRAINT fk_projects_agency_client FOREIGN KEY (agency_id, client_id) REFERENCES public.clients(agency_id, id);

ALTER TABLE ONLY public.tasks
    ADD CONSTRAINT fk_tasks_agency_assignee_membership FOREIGN KEY (agency_id, assignee_user_id) REFERENCES public.memberships(agency_id, user_id);

ALTER TABLE ONLY public.tasks
    ADD CONSTRAINT fk_tasks_agency_project FOREIGN KEY (agency_id, project_id) REFERENCES public.projects(agency_id, id) ON DELETE CASCADE;

ALTER TABLE ONLY public.time_entries
    ADD CONSTRAINT fk_time_entries_agency_membership FOREIGN KEY (agency_id, user_id) REFERENCES public.memberships(agency_id, user_id);

ALTER TABLE ONLY public.time_entries
    ADD CONSTRAINT fk_time_entries_agency_task FOREIGN KEY (agency_id, task_id) REFERENCES public.tasks(agency_id, id) ON DELETE CASCADE;

ALTER TABLE ONLY public.invites
    ADD CONSTRAINT invites_agency_id_fkey FOREIGN KEY (agency_id) REFERENCES public.agencies(id) ON DELETE CASCADE;

ALTER TABLE ONLY public.memberships
    ADD CONSTRAINT memberships_agency_id_fkey FOREIGN KEY (agency_id) REFERENCES public.agencies(id) ON DELETE CASCADE;

ALTER TABLE ONLY public.memberships
    ADD CONSTRAINT memberships_user_id_fkey FOREIGN KEY (user_id) REFERENCES public.users(id) ON DELETE CASCADE;

ALTER TABLE ONLY public.project_members
    ADD CONSTRAINT project_members_agency_id_fkey FOREIGN KEY (agency_id) REFERENCES public.agencies(id) ON DELETE CASCADE;

ALTER TABLE ONLY public.projects
    ADD CONSTRAINT projects_agency_id_fkey FOREIGN KEY (agency_id) REFERENCES public.agencies(id) ON DELETE CASCADE;

ALTER TABLE ONLY public.tasks
    ADD CONSTRAINT tasks_agency_id_fkey FOREIGN KEY (agency_id) REFERENCES public.agencies(id) ON DELETE CASCADE;

ALTER TABLE ONLY public.time_entries
    ADD CONSTRAINT time_entries_agency_id_fkey FOREIGN KEY (agency_id) REFERENCES public.agencies(id) ON DELETE CASCADE;