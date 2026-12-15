---
sessionId: session-261214-200424-sha0
name: agencydesk-assignment-roadmap
---

# Requirements

### Goal
Provide an ordered build roadmap for the assignment only; do not implement anything until the roadmap is approved.

### Ordered Build Blocks
1. **Required** — Establish the Flyway/PostgreSQL tenant schema and seed fixtures for two agencies, users, memberships, clients, projects, tasks, comments, time entries, attachments, and invites; verify tenant-scoped constraints, the membership-based roles/client link, pending-invite uniqueness, and required seed examples.
2. **Required** — Implement login, agency memberships, invitations, and role-based API access, including same-email users across agencies and invite resend/acceptance races; verify independent roles per agency, idempotent invite handling, and cross-tenant requests return 404.
3. **Required** — Build React project/task boards and Spring endpoints for client-owned projects, task status/priority/assignee/due date, visibility, and project assignment; verify agency admins, assigned members, and member-removal behavior follow the defined permissions.
4. **Required** — Build the client portal for viewing only the client’s projects and visible tasks and commenting without task creation or status changes; verify internal content stays hidden across lists, search, filters, and comments, including guessed cross-tenant IDs.
5. **Required** — Add task time entries and per-project hours summaries; verify duration/note/date persistence and that clients cannot see internal time data.
6. **Required** — Add task file attachments with internal/client visibility and client approval or needs-changes status; verify tenant boundaries, visibility rules, and permitted approval transitions.
7. **Required** — Add per-project dashboards with status counts and hours scoped to the viewer; verify agency and client views show only their authorized task counts and hours.
8. **Required** — Deliver `DESIGN.md`, `README.md`, isolation/visibility tests or a proof script, seed data, and a 3–5 minute walkthrough video; verify setup completes within the stated target and the evidence demonstrates tenant and visibility rules.
9. **Bonus** — Add client intake forms; verify a client submission is associated with only the intended agency/client and cannot expose another tenant’s data.
10. **Bonus** — Add automations and notifications; verify triggering and delivery do not cross agency or client visibility boundaries.
11. **Out of scope** — Discuss timeline/Gantt only and do not build it; verify it is documented as a future/discussion item rather than implemented functionality.
12. **Out of scope** — Do not build full CRM features such as leads, deals, or contracts; verify no CRM feature slice is included in the assignment scope.

# Technical Design

### Current Implementation
- `src/main/java/dev/kunal/agencydeskspring/AgencyDeskSpringApplication.java` is the only application class; `src/test/java/dev/kunal/agencydeskspring/AgencyDeskSpringApplicationTests.java` contains only a context-load test.
- `src/main/resources/application.properties` configures PostgreSQL and Hibernate `ddl-auto=validate`; the repository has no entities, controllers, services, repositories, migrations, frontend, or domain tests yet.
- `pom.xml` already includes Spring Data JPA, Security, Validation, PostgreSQL, Flyway, and JJWT. The PDF says React/Python, while the repository guidance specifies Spring; the user chose to keep Spring, so the roadmap uses React UI → Spring Boot API → PostgreSQL.

### Key Decisions
- Follow the existing `AGENTS.md` layering: controller for HTTP only, service for rules, repository for queries; use flat UUID tenant/project IDs, put roles on memberships, enforce `agency_id` and composite tenant foreign keys, and return 404 for cross-tenant or unauthorized access.
- Retain the previously selected schema model: nullable `memberships.client_id` for a client user’s one client per agency; omit `client_contacts`; keep seed rows outside versioned Flyway migrations.
- Build the required user-facing board and portal with React, while retaining this repository’s Spring Boot backend rather than replacing it with Python.

### Proposed Changes
Implement the required capabilities in dependency order: tenant identity and schema, authenticated role-scoped access, project/task board, client portal, time tracking, file approval, and viewer-scoped reporting. Keep authorization and visibility decisions in service/repository paths rather than React or controller-only filters; include regression coverage for all five assignment edge cases and prepare the required submission artifacts. Bonus intake forms and automations follow the required scope; timeline/Gantt and CRM remain excluded.

### Architecture Diagram
React handles presentation, Spring keeps HTTP/authentication separate from business rules and queries, and PostgreSQL/Flyway enforce durable tenant-scoped storage.

```mermaid
graph LR
  R[React UI] --> C[Spring controllers]
  C --> S[Services and authorization]
  S --> Q[Repositories]
  Q --> P[PostgreSQL]
  F[Flyway] --> P
```

### Scope Risks
- `pom.xml` currently declares Java 17 and Spring Boot 4.2.0, while `AGENTS.md` states Java 21 and Spring Boot 3.3; reconcile this repository/configuration discrepancy before implementation without silently changing the selected Spring backend.
- The assignment requires an explicit policy for a project member removed while assigned tasks remain; record the chosen behavior in `DESIGN.md` and cover it in tests rather than leaving it accidental.

# Testing

### Validation Approach
- Add automated tests or a runnable proof script for cross-tenant reads/writes, role scope, client visibility, invite idempotency, and member removal; test API behavior as well as repository visibility decisions.
- Validate schema/migrations and seeded fixtures against PostgreSQL; run `./mvnw test` and confirm the application starts with Hibernate schema validation.
- Verify `README.md` setup steps, required seed examples, the design write-up, and the 3–5 minute demo artifact are present before submission.

### Key Scenarios
- The same email has separate agency memberships and roles; agency members see assigned projects only; clients see only their own client-visible content.
- Cross-tenant IDs, internal tasks/comments/files, and client-disallowed task actions are denied with the documented 404 behavior where applicable.
- Resending/accepting an invite is idempotent; removing a project member follows the documented task-assignment policy.
- Project dashboard task counts and hours respect agency-versus-client visibility; no seed data or report leaks another tenant’s records.

# Delivery Steps

### Step 1: Establish tenant schema, identity, and fixtures
The database foundation supports isolated agencies, per-agency identities/roles, and the assignment’s deterministic seed scenarios.
- Add `src/main/resources/db/migration/V1__init.sql` and configure Flyway in `src/main/resources/application.properties` for the agreed tables, tenant keys, visibility fields, and pending-invite uniqueness.
- Add `scripts/seed.sql` with at least two agencies, a client user, and mixed internal/client-visible tasks; verify migration startup and fixture constraints on PostgreSQL.
- Implement the identity/membership/invite service and persistence paths under `src/main/java/dev/kunal/agencydeskspring/`; verify same-email multi-agency membership and invite resend/acceptance idempotency.

### Step 2: Build project/task boards and the client portal
Agency staff can manage permitted project work while clients see and comment only on their own visible work.
- Add Spring controller/service/repository slices under `src/main/java/dev/kunal/agencydeskspring/` and the React UI under `frontend/` for projects, tasks, assignments, client login, and comments.
- Enforce role and tenant checks in the service/repository path; define the removed-member task assignment policy in `DESIGN.md` and implement it.
- Verify board actions, client restrictions, 404 cross-tenant behavior, and no internal-content leaks in list/search/filter/comment paths.

### ✓ Step 3: Add time tracking and file approval
Task-level time and attachments support internal agency work and the client approval workflow.
- Add time-entry and attachment API/service/repository paths and React views; keep time entries internal and apply the shared visibility model to files.
- Implement client approval/needs-changes transitions for eligible files and reject unauthorized tenant/client updates.
- Verify recorded duration, note, date, per-project hours, file visibility, and allowed approval transitions with automated tests.

### * Step 4: Deliver scoped dashboards and required submission evidence
Each project has a viewer-scoped dashboard and the repository contains the assignment’s required docs, tests, setup, and demo.
- Add project status-count and hours reporting through the existing service/repository authorization path and React dashboard; test agency and client result sets.
- Complete `DESIGN.md`, `README.md`, the proof tests/script, and seed fixtures; verify setup steps and the under-10-minute target.
- Record/check the required 3–5 minute walkthrough demonstrating the app and schema, tenant isolation, visibility, and a key edge case.

### Step 5: Add bonus client intake forms
Clients can submit an intake form without expanding access beyond their agency/client.
- Add the form workflow only after required features pass; enforce tenant-scoped ownership in the Spring service and repository.
- Verify submissions cannot be read across agencies or clients.

### Step 6: Add bonus automations and notifications
Optional automation and notification flows operate only on authorized tenant data.
- Add trigger and notification handling after required deliverables; reuse the existing service authorization and visibility rules.
- Verify triggers and notification payloads cannot disclose another agency’s or an internal-only record.