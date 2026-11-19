# Known Flaws and Gaps

**Reviewed:** 2026-11-17  
**Scope:** Current backend source, SQL setup scripts, and API reference. This is
a record of confirmed issues and open decisions, not a complete security audit.

## High priority

| Finding | Evidence and impact | Recommended action |
|---|---|---|
| No authentication or authorization | The API exposes student, faculty, club, equipment, activity, and booking reads/writes without an identity or permission check. Anyone who can reach the server can invoke them. Booking approval/cancellation policy is also undefined. | Define an identity provider and roles/permissions before exposing the service outside a trusted local environment. Protect all write routes and especially booking status transitions. |
| Database credentials are hard-coded | [`application.properties`](../backend/src/main/resources/application.properties) contains a database username/password in source-controlled configuration, and the configured user is `root`. | Move secrets to environment/secret configuration, use a least-privilege application account, and rotate the credential if it is real or has been shared. Do not copy the existing value into documentation or logs. |
| Existing databases are not migrated | [`smart_campus.sql`](../database/smart_campus.sql) uses `CREATE TABLE IF NOT EXISTS`, while Hibernate is configured with `ddl-auto=none`. Re-running the setup script will not update tables created with the earlier `student_id` schema or repair a partially completed setup. | Add a versioned migration for existing data, or recreate only a confirmed-empty development database before running the bootstrap script. Back up data before any reset. |

## Input validation and data integrity

| Finding | Evidence and impact | Recommended action |
|---|---|---|
| USN has no format or normalization rule | The API requires a nonblank USN of at most 12 characters, and the SQL column is `VARCHAR(12)` primary key. There is no pattern, case, or whitespace normalization rule. Arbitrary strings that meet the length check can be stored. Existing USNs cannot be changed through the student `PUT`/`PATCH` routes. | Agree on the institution's exact USN grammar, then validate and normalize consistently on create and lookup. Keep the primary key immutable unless a key-change workflow is designed. |
| Email syntax is not validated | Student and faculty email values are checked for presence, length, and uniqueness, but not email format. | Add explicit format validation at the API boundary. |
| Some numeric upper bounds are only enforced by MySQL | For example, course credits are checked as positive in Java but the SQL type is `TINYINT UNSIGNED`; classroom capacity is checked as positive but the SQL type is `SMALLINT UNSIGNED`. Oversized values can reach persistence and become a database conflict (`409`) instead of a clear input error (`400`). | Validate the SQL type's maximum at the API boundary and return a field-specific `400`. Keep database constraints as the final guard. |
| Required strings are not trimmed | The shared validator rejects null/blank strings and checks maximum length, but returns the original string unchanged. Leading/trailing whitespace can therefore be stored. | Decide which fields should be trimmed and apply that consistently; do not silently change identifiers without confirming the USN rule. |
| Membership and resource availability policies are incomplete | Booking creation verifies that a club membership exists, but does not require `membershipStatus = Active`. It verifies resource existence, but does not prevent booking a classroom/equipment item marked `Unavailable`, `Maintenance`, or `In Use`. | Decide and document the active-membership and bookable-status policies, then enforce them in the booking service and test them. |
| Booking status changes are unavailable | `PUT /api/bookings/{bookingId}` rejects status changes, and there is no status endpoint. The API guide defers approval/rejection/cancellation until authorization is defined. | Add status transitions only with a defined authorization policy and transition rules. |

## Reliability and API behavior

| Finding | Evidence and impact | Recommended action |
|---|---|---|
| No automated tests are present | `backend/src/test` has no test files. A successful Maven test command currently verifies compilation but does not exercise CRUD, error mapping, schema compatibility, or booking behavior. | Add focused unit tests and MySQL 8 integration tests for constraints, foreign keys, views, and booking workflows. |
| Booking concurrency is unverified | Availability checks are advisory; the service checks overlaps and the SQL triggers lock the resource row. No concurrent integration test has verified that only one conflicting booking can commit under the deployed MySQL transaction isolation level. | Add a concurrent MySQL integration test before claiming concurrency safety; adjust locking if the test demonstrates a race. |
| API startup/runtime is unconfirmed | A previous Java debug launch timed out and no active debug session was found. The routes have not been smoke-tested against the configured database. | Verify the schema and datasource, start the backend, then probe the documented endpoints and inspect startup logs. |
| Unexpected errors may have inconsistent response bodies | The API exception handler covers not-found, input, JSON-read, and data-integrity errors. Other exceptions and some parameter-conversion failures fall through to Spring Boot's default handling. | Add explicit handlers for expected request-binding failures and define a safe, consistent generic 500 response without exposing internals. |
| List endpoints are unbounded | Current collection endpoints return all matching records and have no pagination or filters. Large tables can cause slow responses and high memory use. | Add bounded pagination and allow-listed filters/sorts for collection endpoints. |
| JPA entities are used as request and response models | Controllers accept and return persistence entities directly rather than separate request/response DTOs. This couples the public API to the database model and can expose new entity fields unintentionally as the model evolves. | Introduce DTOs for the API boundary and map them to entities explicitly. |
| Business logic is not consistently layered | Several controllers directly call repositories and perform validation there; only booking logic has a service. This makes multi-record operations harder to test and maintain. | Move cross-record validation and transactional workflows into services, leaving controllers responsible for HTTP mapping. |

## Configuration and project consistency

| Finding | Evidence and impact | Recommended action |
|---|---|---|
| Java target is not the latest LTS requested earlier | [`pom.xml`](../backend/pom.xml) currently sets `java.version` to `21`; Java 25 is the latest LTS as of this review date. | Upgrade the Maven target and build/runtime environment to Java 25 if the earlier runtime-upgrade request still applies. |
| SQL logging is enabled | `application.properties` sets `spring.jpa.show-sql=true`, which can produce verbose SQL logs and expose query data in shared logs. | Disable SQL logging outside local development; use controlled, parameter-safe diagnostics when needed. |
| A legacy SQL initializer can be mistaken for the current schema | [`init.sql`](../database/init.sql) creates a separate `student_management_system` with a different student table contract. The backend uses `smart_campus`. | Label the legacy script clearly or remove it after confirming it is no longer needed; use `smart_campus.sql` for this API. |

## Known non-issues / intentional gaps

- Course enrollment is not implemented because no enrollment table exists in the schema.
- The detail views are read-only by design.
- Booking status transitions are intentionally withheld until authorization rules exist.
- The setup script is a bootstrap, not a migration tool; existing tables require an explicit migration or a confirmed-empty development database.
