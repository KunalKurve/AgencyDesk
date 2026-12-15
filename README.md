# AgencyDesk

**Loom walkthrough:** [Add Loom recording URL](https://www.loom.com/share/REPLACE_WITH_VIDEO_ID)

AgencyDesk is a tenant-scoped project and task management API for agencies and their clients. Agency membership determines access; the same user can have different roles in different agencies.

## Current functionality

- JWT login, per-agency membership listing, and agency-scoped invite creation, resend, and acceptance.
- Agency-scoped project listing and creation, project-member management, and role-scoped task listing, creation, retrieval, and updates.
- Task comments with client visibility, staff time entries, and project hours scoped to the viewer.
- Task file upload, listing, and download with client visibility and client approval or change requests.
- Project dashboards with viewer-scoped task counts and hours.

This README describes the backend routes currently implemented in this repository; it does not imply that planned features are available.

The frontend is a single static HTML page served by Spring rather than a React app. The repository has no React build pipeline, so the static page keeps the demo dependency-free and uses same-origin `fetch` calls.

Not built: client intake forms, notifications, Gantt, or CRM.

## Technology

- Java 21
- Spring Boot 3.3.5 and Maven
- PostgreSQL 16
- Spring Data JPA, Spring Security, Flyway, and JJWT

## Prerequisites

- JDK 21
- PostgreSQL 16 running locally
- A PostgreSQL login role named `agencydesk`

Create the local database with the application role as its owner so it can create tables in the `public` schema:

```bash
createdb -O agencydesk agencydesk_spring
```

The default local datasource settings are `jdbc:postgresql://localhost:5432/agencydesk_spring`, username `agencydesk`, and password `agencydesk`. Override them with `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, and `SPRING_DATASOURCE_PASSWORD` when needed. Set `AGENCYDESK_JWT_SECRET` to a private signing secret for local use; the built-in fallback is for development only and must not be used in a deployed environment.

## Run locally

Start the application from the project root:

```bash
./mvnw spring-boot:run
```

On startup, Flyway applies `src/main/resources/db/migration/V1__init.sql`. Hibernate validates the resulting schema; it does not create or update tables.

### Load sample data

After the first successful startup has applied the migration, load the optional sample records:

```bash
psql -h localhost -U agencydesk -d agencydesk_spring -f scripts/seed.sql
```

Use these four seeded email accounts to log in; all use the password `demo-password`:

| Email | Password | Agency role(s) |
| --- | --- | --- |
| `sam@clientco.test` | `demo-password` | Client user at Northwind; agency admin at Bluepeak |
| `jamie@northwind.test` | `demo-password` | Agency admin at Northwind |
| `taylor@northwind.test` | `demo-password` | Agency member at Northwind |
| `morgan@bluepeak.test` | `demo-password` | Agency member at Bluepeak |

The seed script is intended for local development and can be run again safely for its existing fixture IDs.

## API overview

The application listens on port `8080` by default. Except for login and invite acceptance, API requests require a bearer token. Agency-scoped endpoints also require `X-Agency-Id` with an agency where the caller has a membership.

| Method | Route | Access / purpose |
| --- | --- | --- |
| `POST` | `/auth/login` | Public; exchange email and password for a JWT. |
| `GET` | `/auth/me` | Authenticated; list the caller's agencies and role in each. |
| `POST` | `/invites` | Authenticated; requires a valid `X-Agency-Id` membership; create an invite. |
| `POST` | `/invites/{inviteId}/resend` | Authenticated; requires a valid `X-Agency-Id` membership; resend an invite. |
| `POST` | `/invites/{token}/accept` | Public; accept an invite. |
| `GET` | `/projects` | Agency-scoped; admins see all agency projects, members see their assigned projects. |
| `POST` | `/projects` | Agency admins only; create a project. |
| `GET` | `/projects/{projectId}/tasks` | Agency-scoped; list visible tasks, optionally filtered by status, priority, or title search. |
| `POST` | `/projects/{projectId}/tasks` | Agency-scoped; create a task in a project. |
| `GET` | `/tasks/{taskId}` | Agency-scoped; retrieve a task. |
| `PATCH` | `/tasks/{taskId}` | Agency-scoped; update task fields. |
| `GET` | `/tasks/{taskId}/comments` | List comments; clients see only client-visible comments on tasks they can access. |
| `POST` | `/tasks/{taskId}/comments` | Post a comment on a task the caller can access. |
| `GET` | `/tasks/{taskId}/time-entries` | Agency staff only; list a task’s time entries. |
| `POST` | `/tasks/{taskId}/time-entries` | Agency staff only; log minutes, note, and entry date. |
| `GET` | `/tasks/{taskId}/files` | List task files; clients see only client-visible files. |
| `POST` | `/tasks/{taskId}/files` | Agency staff only; upload a task file. |
| `GET` | `/files/{fileId}/download` | Download a file visible to the caller. |
| `POST` | `/files/{fileId}/approval` | Client users only; approve a visible file or request changes. |
| `POST` | `/projects/{projectId}/members/{userId}` | Agency admins only; add an agency member to a project. |
| `DELETE` | `/projects/{projectId}/members/{userId}` | Agency admins only; remove a project member. |
| `GET` | `/projects/{projectId}/dashboard` | Agency-scoped; return viewer-visible task counts and hours. |
| `GET` | `/projects/{projectId}/hours` | Agency-scoped; return the project’s viewer-scoped hours total. |

Missing agency membership, cross-agency resources, and disallowed role access are intentionally reported as `404 Not Found` rather than `403 Forbidden`.

## Tests

Run the test suite with:

```bash
./mvnw test
```

Full suite result on 2026-12-15: `./mvnw -q test` passed (exit code 0) against PostgreSQL 16.16; Flyway validation succeeded.

Tests that load the Spring application context need a reachable PostgreSQL database configured with the same datasource settings.