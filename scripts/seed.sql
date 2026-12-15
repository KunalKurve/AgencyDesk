-- All sample users use the password: demo-password
BEGIN;

INSERT INTO public.agencies (id, name, slug)
VALUES
    ('00000000-0000-0000-0000-000000000001', 'Northwind', 'northwind'),
    ('00000000-0000-0000-0000-000000000002', 'Bluepeak', 'bluepeak')
ON CONFLICT (id) DO NOTHING;

INSERT INTO public.users (id, email, password_hash, full_name)
VALUES
    ('00000000-0000-0000-0000-000000000101', 'sam@clientco.test', '$2a$10$RSKVqaf.PgSBhq0DWJ4Tmuok3XOWBCET.brAbUjJTUdzOKAPEqyW2', 'Sam Client'),
    ('00000000-0000-0000-0000-000000000102', 'jamie@northwind.test', '$2a$10$RSKVqaf.PgSBhq0DWJ4Tmuok3XOWBCET.brAbUjJTUdzOKAPEqyW2', 'Jamie Northwind'),
    ('00000000-0000-0000-0000-000000000103', 'taylor@northwind.test', '$2a$10$RSKVqaf.PgSBhq0DWJ4Tmuok3XOWBCET.brAbUjJTUdzOKAPEqyW2', 'Taylor Northwind'),
    ('00000000-0000-0000-0000-000000000104', 'morgan@bluepeak.test', '$2a$10$RSKVqaf.PgSBhq0DWJ4Tmuok3XOWBCET.brAbUjJTUdzOKAPEqyW2', 'Morgan Bluepeak')
ON CONFLICT (id) DO NOTHING;

INSERT INTO public.clients (id, agency_id, name, billing_email)
VALUES
    ('00000000-0000-0000-0000-000000000201', '00000000-0000-0000-0000-000000000001', 'ClientCo', 'billing@clientco.test'),
    ('00000000-0000-0000-0000-000000000202', '00000000-0000-0000-0000-000000000002', 'Bluepeak Studio', 'billing@bluepeak.test')
ON CONFLICT (id) DO NOTHING;

INSERT INTO public.memberships (id, agency_id, user_id, role)
VALUES
    ('00000000-0000-0000-0000-000000001101', '00000000-0000-0000-0000-000000000001', '00000000-0000-0000-0000-000000000101', 'client_user'),
    ('00000000-0000-0000-0000-000000001102', '00000000-0000-0000-0000-000000000002', '00000000-0000-0000-0000-000000000101', 'agency_admin'),
    ('00000000-0000-0000-0000-000000001103', '00000000-0000-0000-0000-000000000001', '00000000-0000-0000-0000-000000000102', 'agency_admin'),
    ('00000000-0000-0000-0000-000000001104', '00000000-0000-0000-0000-000000000001', '00000000-0000-0000-0000-000000000103', 'agency_member'),
    ('00000000-0000-0000-0000-000000000105', '00000000-0000-0000-0000-000000000002', '00000000-0000-0000-0000-000000000104', 'agency_member')
ON CONFLICT (agency_id, user_id) DO UPDATE SET role = EXCLUDED.role;

INSERT INTO public.client_contacts (id, agency_id, client_id, user_id, title, is_primary)
VALUES
    ('00000000-0000-0000-0000-000000002101', '00000000-0000-0000-0000-000000000001', '00000000-0000-0000-0000-000000000201', '00000000-0000-0000-0000-000000000101', 'Client contact', true)
ON CONFLICT (agency_id, client_id, user_id) DO NOTHING;

INSERT INTO public.projects (id, agency_id, client_id, name, description, status, starts_at, due_at)
VALUES
    ('00000000-0000-0000-0000-000000000301', '00000000-0000-0000-0000-000000000001', '00000000-0000-0000-0000-000000000201', 'ClientCo website refresh', 'Website work for the Northwind client.', 'active', '2026-01-01 00:00:00+00', '2026-12-30 00:00:00+00'),
    ('00000000-0000-0000-0000-000000000302', '00000000-0000-0000-0000-000000000002', '00000000-0000-0000-0000-000000000202', 'Bluepeak brand refresh', 'Brand work for the Bluepeak client.', 'active', '2026-01-01 00:00:00+00', '2026-12-30 00:00:00+00')
ON CONFLICT (id) DO NOTHING;

INSERT INTO public.project_members (id, agency_id, project_id, user_id)
VALUES
    ('00000000-0000-0000-0000-000000003101', '00000000-0000-0000-0000-000000000001', '00000000-0000-0000-0000-000000000301', '00000000-0000-0000-0000-000000000102'),
    ('00000000-0000-0000-0000-000000003102', '00000000-0000-0000-0000-000000000001', '00000000-0000-0000-0000-000000000301', '00000000-0000-0000-0000-000000000103'),
    ('00000000-0000-0000-0000-000000003103', '00000000-0000-0000-0000-000000000002', '00000000-0000-0000-0000-000000000302', '00000000-0000-0000-0000-000000000101'),
    ('00000000-0000-0000-0000-000000003104', '00000000-0000-0000-0000-000000000002', '00000000-0000-0000-0000-000000000302', '00000000-0000-0000-0000-000000000104')
ON CONFLICT (agency_id, project_id, user_id) DO NOTHING;

INSERT INTO public.tasks (id, agency_id, project_id, assignee_user_id, title, description, status, priority, is_client_visible, due_at)
VALUES
    ('00000000-0000-0000-0000-000000000401', '00000000-0000-0000-0000-000000000001', '00000000-0000-0000-0000-000000000301', '00000000-0000-0000-0000-000000000103', 'Review homepage wireframes', 'Review the proposed homepage layouts.', 'in_progress', 'high', true, '2026-12-20 00:00:00+00'),
    ('00000000-0000-0000-0000-000000000402', '00000000-0000-0000-0000-000000000001', '00000000-0000-0000-0000-000000000301', '00000000-0000-0000-0000-000000000102', 'Prepare internal estimate', 'Internal effort and budget review.', 'todo', 'medium', false, '2026-12-22 00:00:00+00'),
    ('00000000-0000-0000-0000-000000000403', '00000000-0000-0000-0000-000000000002', '00000000-0000-0000-0000-000000000302', '00000000-0000-0000-0000-000000000104', 'Draft brand guidelines', 'Prepare the first brand guideline draft.', 'todo', 'medium', true, '2026-12-24 00:00:00+00'),
    ('00000000-0000-0000-0000-000000000404', '00000000-0000-0000-0000-000000000002', '00000000-0000-0000-0000-000000000302', '00000000-0000-0000-0000-000000000101', 'Review internal margin assumptions', 'Internal-only planning.', 'todo', 'low', false, '2026-12-26 00:00:00+00')
ON CONFLICT (id) DO NOTHING;

INSERT INTO public.files (
    id, agency_id, project_id, task_id, uploaded_by_user_id, filename, storage_key,
    content_type, size_bytes, approval_status, is_client_visible
)
VALUES
    ('00000000-0000-0000-0000-000000000501', '00000000-0000-0000-0000-000000000001',
     '00000000-0000-0000-0000-000000000301', '00000000-0000-0000-0000-000000000401',
     '00000000-0000-0000-0000-000000000102', 'homepage-mockup.pdf',
     'seed/homepage-mockup.pdf', 'application/pdf', 2048, 'pending', true),
    ('00000000-0000-0000-0000-000000000502', '00000000-0000-0000-0000-000000000001',
     '00000000-0000-0000-0000-000000000301', '00000000-0000-0000-0000-000000000401',
     '00000000-0000-0000-0000-000000000102', 'internal-review-notes.pdf',
     'seed/internal-review-notes.pdf', 'application/pdf', 1024, 'pending', false)
ON CONFLICT (id) DO NOTHING;

INSERT INTO public.comments (id, agency_id, task_id, author_user_id, body, is_client_visible)
VALUES (
    '00000000-0000-0000-0000-000000000601',
    '00000000-0000-0000-0000-000000000001',
    '00000000-0000-0000-0000-000000000401',
    '00000000-0000-0000-0000-000000000102',
    'Internal review note: confirm the final homepage copy with the design team.',
    false
)
ON CONFLICT (id) DO NOTHING;

COMMIT;