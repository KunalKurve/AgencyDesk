# AgencyDesk — Spring Boot

Java 21, Spring Boot 3.3, Maven, PostgreSQL 16, Flyway, Spring Security + JJWT, JPA.
Run: `./mvnw spring-boot:run`  |  Tests: `./mvnw test`  |  DB: docker compose up -d db (or local postgres:5432)

Layers: controller (HTTP only) → service (all rules) → repository (queries only).
Entities are FLAT: UUID agencyId, UUID projectId. No @ManyToOne, no @IdClass.
Every table has agency_id. Composite FK: (agency_id, project_id) -> projects(agency_id, id).
Role lives on memberships, never on users. JWT holds only the user id.
Cross-tenant or unauthorized = 404, never 403.
One repository method decides visibility. No filters in controllers.
No Lombok. No new dependencies without asking. Show a plan and wait before writing.
