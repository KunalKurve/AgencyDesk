ALTER TABLE public.comments
    ADD COLUMN is_client_visible boolean DEFAULT false NOT NULL;