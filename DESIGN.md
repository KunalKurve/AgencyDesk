### Tenant boundaries

Tenant-owned rows carry an `agency_id`. Composite foreign keys pair that value with each parent ID, such as a task’s `(agency_id, project_id)` referencing `(agency_id, id)` on projects. The database therefore rejects links across agencies, even if an application check is missed.

### Client visibility

Task lists and reads use one repository visibility query: it scopes by agency, then checks project membership for staff or client ownership and `is_client_visible` for clients. Hidden or cross-agency records return 404, not 403; comment and file lookups also restrict client results to visible records.

### Identity and roles

Users are global, while memberships connect a user to an agency and hold that agency’s role. One person can therefore have separate roles in multiple agencies. The JWT contains only the user ID; the selected agency membership supplies the role for each request.

### Invite races

Two concurrent requests can both check for a pending invite and find none, so a service check alone cannot guarantee uniqueness. The service lock helps requests reuse an existing pending row, but PostgreSQL’s partial unique index is the final guard: it allows only one pending invite per agency, email, and client. `COALESCE` makes a missing client ID participate in that uniqueness rule. Invite acceptance also locks the invite row and treats an already-accepted invite as complete.