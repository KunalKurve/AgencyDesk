### Tenant boundaries

Tenant-owned rows carry an `agency_id`. Composite foreign keys pair that value with each parent ID, such as a task’s `(agency_id, project_id)` referencing `(agency_id, id)` on projects. The database therefore rejects links across agencies, even if an application check is missed.

### Client visibility

Task lists and reads use one repository visibility query: it scopes by agency, then checks project membership for staff or client ownership and `is_client_visible` for clients. Hidden or cross-agency records return 404, not 403; comment and file lookups also restrict client results to visible records.

### Identity and roles

Users are global, while memberships connect a user to an agency and hold that agency’s role. One person can therefore have separate roles in multiple agencies. The JWT contains only the user ID; the selected agency membership supplies the role for each request.

### Invite races

Concurrent invite requests can both see no pending invite, so the service locks the invite key and reuses an existing pending row. A partial unique database index enforces one pending invite per agency, email, and client; `COALESCE` makes a missing client ID participate in uniqueness. Invite acceptance locks the invite row and treats an already-accepted invite as complete.