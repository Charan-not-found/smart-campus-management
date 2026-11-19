# Smart Campus Management System — API Integration Task Guide

## 1. Purpose of this guide

This document is the implementation brief for integrating the complete `smart_campus` MySQL database into the project's backend API.

The task is to make every feature represented by the database available to the frontend through a consistent REST API. The API must validate requests, enforce business rules, execute safe database operations, and return predictable JSON responses.

**Primary reference:** [`smart_campus.sql`](../database/smart_campus.sql)

**Known project direction:** Java backend + MySQL database, with a separate frontend communicating with the backend. Use the Java framework and project structure already present. If the project has not selected a framework, agree on one before scaffolding; do not silently introduce a second backend architecture.

> This is an implementation guide, not a claim that the API has already been changed. The API source code was not included with the SQL file, so actual controller/service/repository files must be integrated into the existing codebase by the developer or coding agent.

---

## 2. Overall task

Implement API support for all database modules:

1. Students
2. Faculty
3. Clubs
4. Club memberships
5. Courses
6. Classrooms
7. Equipment
8. Campus activities
9. Resource bookings
10. Read-only detail views:
   - `club_members_details`
   - `resource_booking_details`

The backend must use the supplied schema as its source of truth. Do not rename columns, change enum values, or invent tables/relationships without documenting and agreeing on a schema migration.

### Expected request flow

```text
Frontend
   |
   | HTTP + JSON
   v
API Controller / Route
   |
   v
Service Layer
   |  - validation
   |  - business rules
   |  - transaction boundaries
   v
Repository / DAO Layer
   |  - parameterized SQL
   |  - JDBC / existing persistence technology
   v
MySQL: smart_campus
```

Controllers should not contain SQL. Repositories should not contain HTTP response logic. Business rules that span multiple queries belong in services and must run in database transactions where appropriate.

---

## 3. Database contract

Use the exact table and column names below.

### 3.1 `students`

| Column | Meaning / API handling |
|---|---|
| `usn` | Required primary key; max 12 characters |
| `full_name` | Required, max 100 |
| `email` | Required, unique, max 100 |
| `phone_no` | Optional, max 15; keep as a string |
| `department` | Required, max 100 |
| `year_of_study` | Optional; if present, integer 1–4 |

USN is the student key used by all student relationships and foreign keys.

### 3.2 `faculty`

| Column | Meaning / API handling |
|---|---|
| `faculty_id` | Auto-generated primary key |
| `full_name` | Required, max 100 |
| `email` | Required, unique, max 100 |
| `phone_no` | Optional, max 15; string |
| `department` | Required, max 100 |
| `designation` | Required, max 50 |

### 3.3 `clubs`

| Column | Meaning / API handling |
|---|---|
| `club_id` | Auto-generated primary key |
| `club_name` | Required, unique, max 100 |
| `club_category` | Required, max 50 |
| `description` | Optional, max 255 |
| `faculty_coordinator_id` | Optional FK to `faculty.faculty_id` |
| `established_date` | Optional date |
| `status` | `Active` or `Inactive`; default `Active` |

When a faculty coordinator is deleted, MySQL sets this reference to `NULL`. The API must handle that state.

### 3.4 `club_members`

This is a many-to-many relationship between clubs and students.

| Column | Meaning / API handling |
|---|---|
| `club_id` | Required FK |
| `usn` | Required FK to `students.usn` |
| `role` | Required, max 50 |
| `joined_date` | Optional date |
| `membership_status` | `Active`, `Inactive`, or `Suspended`; default `Active` |
| `responsibilities` | Optional, max 255 |

The composite primary key is `(club_id, usn)`. A student can join multiple clubs, but cannot be added to the same club twice.

### 3.5 `courses`

| Column | Meaning / API handling |
|---|---|
| `course_code` | Required primary key, max 20 |
| `course_name` | Required, max 100 |
| `department` | Required, max 100 |
| `credits` | Required positive integer; MySQL type is `TINYINT` |
| `faculty_id` | Optional FK to faculty |

A faculty deletion sets `faculty_id` to `NULL`.

**Schema limitation:** There is no student-course enrollment table. Do not implement enrollment, student course registrations, or student-specific course lists as if they are stored in this schema.

### 3.6 `classrooms`

The composite primary key is `(room_number, building_name, floor_number)`.

| Column | Meaning / API handling |
|---|---|
| `room_number` | Required, max 20 |
| `building_name` | `Old Building` or `New Building` |
| `floor_number` | Required integer, zero or greater |
| `capacity` | Required positive integer |
| `room_type` | Required, max 50 |
| `status` | `Available`, `Unavailable`, or `Maintenance`; default `Available` |
| `description` | Optional, max 255 |

Every endpoint that identifies a classroom must use all three key fields. Do not assume `room_number` is globally unique.

### 3.7 `equipment`

| Column | Meaning / API handling |
|---|---|
| `equipment_id` | Auto-generated primary key |
| `equipment_name` | Required, max 100 |
| `equipment_type` | Required, max 50 |
| `building_name` | `Old Building` or `New Building` |
| `room_number` | Required; part of classroom FK |
| `floor_number` | Required; part of classroom FK |
| `status` | `Available`, `In Use`, `Maintenance`, or `Unavailable` |
| `description` | Optional, max 255 |

Equipment must reference an existing classroom using `(room_number, building_name, floor_number)`.

### 3.8 `campus_activities`

| Column | Meaning / API handling |
|---|---|
| `activity_id` | Auto-generated primary key |
| `activity_name` | Required, max 100 |
| `activity_type` | Required, max 50 |
| `description` | Optional, max 255 |
| `activity_date` | Required date |
| `start_time` | Required time |
| `end_time` | Required time and later than `start_time` |
| `location` | Required, max 150 |
| `status` | `Scheduled`, `Ongoing`, `Completed`, or `Cancelled` |
| `organizer_usn` | Optional FK to `students.usn` |

The schema does not currently enforce activity overlap rules. Do not claim that it does. If activity overlap prevention is required, define the policy and implement it separately.

### 3.9 `resource_bookings`

This is the most business-rule-heavy module.

| Column | Meaning / API handling |
|---|---|
| `booking_id` | Auto-generated primary key |
| `faculty_id` | Used for faculty-owned booking |
| `club_id` | Used with `usn` for club-member booking |
| `usn` | Used with `club_id` for club-member booking |
| `resource_type` | `Classroom` or `Equipment` |
| `room_number` | Classroom booking only |
| `building_name` | Classroom booking only |
| `floor_number` | Classroom booking only |
| `equipment_id` | Equipment booking only |
| `booking_date` | Required date |
| `start_time` | Required time |
| `end_time` | Required and later than start |
| `purpose` | Required, max 255 |
| `booking_status` | `Pending`, `Approved`, `Rejected`, or `Cancelled`; default `Pending` |

Database constraints enforce:

- Exactly one owner form:
  - Faculty booking: `faculty_id` is non-null, `club_id` and `usn` are null.
  - Club booking: `club_id` and `usn` are both non-null, `faculty_id` is null.
- Club booking owner must be an existing `(club_id, usn)` membership.
- Classroom booking must provide all classroom key fields and leave `equipment_id` null.
- Equipment booking must provide `equipment_id` and leave classroom fields null.
- `end_time` must be later than `start_time`.
- The overlap triggers check `Pending` and `Approved` bookings for the same resource and date.

The overlap test is:

```sql
new_start < existing_end
AND new_end > existing_start
```

This allows adjacent bookings, e.g. 10:00–11:00 and 11:00–12:00, but rejects intersecting intervals.

**Important implementation requirement:** Treat booking creation, rescheduling, and status changes as transactional operations. Preserve the database trigger checks and handle their SQL error cleanly. Do not rely only on a frontend availability check; two users can submit at nearly the same time. Confirm the actual trigger/locking behavior against the deployed MySQL version with concurrent integration tests. If concurrency guarantees are insufficient, implement a documented locking strategy in the service/repository layer (lock the target classroom/equipment row in a transaction before checking and inserting/updating). Do not claim concurrency safety until tested.

---

## 4. API conventions

Use a consistent base path, for example:

```text
/api/v1
```

Use JSON request and response bodies, UTF-8, and appropriate HTTP status codes.

### Recommended response shape

Success:

```json
{
  "data": {},
  "message": "Student created successfully"
}
```

List responses may include pagination metadata:

```json
{
  "data": [],
  "pagination": {
    "page": 0,
    "size": 20,
    "totalElements": 0,
    "totalPages": 0
  }
}
```

Validation or business-rule error:

```json
{
  "error": {
    "code": "BOOKING_CONFLICT",
    "message": "Resource is already booked for this time slot",
    "details": []
  }
}
```

Do not expose SQL text, stack traces, credentials, or internal database details to clients.

### HTTP status guidance

| Status | Use |
|---|---|
| `200 OK` | Successful read/update/status change |
| `201 Created` | Successful creation |
| `204 No Content` | Successful deletion with no response body |
| `400 Bad Request` | Invalid JSON, malformed input, invalid enum/date/time |
| `404 Not Found` | Requested record does not exist |
| `409 Conflict` | Duplicate unique key, duplicate membership, booking overlap, FK/business conflict |
| `500 Internal Server Error` | Unexpected server-side failure |

Use a global exception handler so every endpoint returns the same error format.

### General requirements

- Use prepared statements / parameterized repository queries. Never concatenate user input into SQL.
- Validate required fields and lengths before executing SQL.
- Keep phone numbers as strings; do not parse them as integers.
- Use `LocalDate` and `LocalTime` (or equivalent) for SQL `DATE` and `TIME`.
- Return generated IDs after inserts.
- Use pagination for potentially large list endpoints.
- Add filtering and sorting only with allow-listed column names.
- Do not return database passwords or connection strings from the API.
- Configure DB credentials outside source control (environment variables or the project's secret configuration).
- Use transactions for multi-query operations.
- Do not let the frontend connect directly to MySQL.

---

## 5. Required REST endpoints

These are the minimum endpoint contracts. Follow existing project naming conventions if they differ, but retain the functionality.

### 5.1 Students

| Method | Endpoint | Purpose |
|---|---|---|
| `POST` | `/students` | Create student |
| `GET` | `/students` | List students; support pagination and filters |
| `GET` | `/students/{usn}` | Get student by USN |
| `PUT` | `/students/{usn}` | Replace/update student details |
| `PATCH` | `/students/{usn}` | Partially update student |
| `DELETE` | `/students/{usn}` | Delete student, subject to FK behavior |
| `GET` | `/students/{usn}/clubs` | List club memberships |

Suggested filters: `department`, `yearOfStudy`, and text search over name/email/USN.

### 5.2 Faculty

| Method | Endpoint | Purpose |
|---|---|---|
| `POST` | `/faculty` | Create faculty |
| `GET` | `/faculty` | List/search faculty |
| `GET` | `/faculty/{facultyId}` | Get faculty |
| `PUT` | `/faculty/{facultyId}` | Update faculty |
| `DELETE` | `/faculty/{facultyId}` | Delete faculty; linked club/course coordinator references become null |

Suggested filters: `department`, `designation`, and name/email search.

### 5.3 Clubs

| Method | Endpoint | Purpose |
|---|---|---|
| `POST` | `/clubs` | Create club |
| `GET` | `/clubs` | List clubs; filter by category/status |
| `GET` | `/clubs/{clubId}` | Get club |
| `PUT` | `/clubs/{clubId}` | Update club |
| `PATCH` | `/clubs/{clubId}/status` | Change active/inactive status |
| `DELETE` | `/clubs/{clubId}` | Delete club; memberships cascade-delete |

Allow assigning or clearing `faculty_coordinator_id`. Verify a supplied faculty ID exists.

### 5.4 Club memberships

| Method | Endpoint | Purpose |
|---|---|---|
| `POST` | `/clubs/{clubId}/members` | Add student to club |
| `GET` | `/clubs/{clubId}/members` | List members, preferably using `club_members_details` |
| `GET` | `/clubs/{clubId}/members/{usn}` | Get a specific membership |
| `PUT` | `/clubs/{clubId}/members/{usn}` | Update role, join date, status, responsibilities |
| `DELETE` | `/clubs/{clubId}/members/{usn}` | Remove membership |
| `GET` | `/club-memberships` | Search memberships across clubs/students |

The create endpoint must reject duplicate `(club_id, usn)` pairs and verify both referenced records exist. The booking feature must use an actual membership, not merely a USN and club ID supplied independently.

### 5.5 Courses

| Method | Endpoint | Purpose |
|---|---|---|
| `POST` | `/courses` | Create course |
| `GET` | `/courses` | List/filter courses |
| `GET` | `/courses/{courseCode}` | Get course |
| `PUT` | `/courses/{courseCode}` | Update course |
| `DELETE` | `/courses/{courseCode}` | Delete course |

Suggested filters: `department`, `facultyId`. Validate positive credits and faculty existence.

Do not add student enrollment endpoints unless a separate enrollment table and requirements are approved.

### 5.6 Classrooms

| Method | Endpoint | Purpose |
|---|---|---|
| `POST` | `/classrooms` | Create classroom |
| `GET` | `/classrooms` | List/filter classrooms |
| `GET` | `/classrooms/{buildingName}/{floorNumber}/{roomNumber}` | Get classroom using all primary-key fields |
| `PUT` | `/classrooms/{buildingName}/{floorNumber}/{roomNumber}` | Update classroom |
| `PATCH` | `/classrooms/{buildingName}/{floorNumber}/{roomNumber}/status` | Change status |
| `DELETE` | `/classrooms/{buildingName}/{floorNumber}/{roomNumber}` | Delete classroom if no dependent equipment/bookings block it |

Suggested filters: building, floor, room type, minimum capacity, and status.

### 5.7 Equipment

| Method | Endpoint | Purpose |
|---|---|---|
| `POST` | `/equipment` | Add equipment to a classroom |
| `GET` | `/equipment` | List/filter equipment |
| `GET` | `/equipment/{equipmentId}` | Get equipment |
| `PUT` | `/equipment/{equipmentId}` | Update equipment |
| `PATCH` | `/equipment/{equipmentId}/status` | Change equipment status |
| `DELETE` | `/equipment/{equipmentId}` | Delete equipment if no booking FK prevents it |

Suggested filters: `equipmentType`, `status`, `buildingName`, `roomNumber`, and `floorNumber`.

Validate that the referenced classroom exists.

### 5.8 Campus activities

| Method | Endpoint | Purpose |
|---|---|---|
| `POST` | `/activities` | Create activity |
| `GET` | `/activities` | List/filter activities |
| `GET` | `/activities/{activityId}` | Get activity |
| `PUT` | `/activities/{activityId}` | Update activity |
| `PATCH` | `/activities/{activityId}/status` | Change activity status |
| `DELETE` | `/activities/{activityId}` | Delete activity |

Suggested filters: date/date range, type, status, location, and organizer USN.

Validate `end_time > start_time`. If an organizer is supplied, verify that student exists.

### 5.9 Resource bookings

| Method | Endpoint | Purpose |
|---|---|---|
| `POST` | `/bookings` | Create booking |
| `GET` | `/bookings` | List/search bookings |
| `GET` | `/bookings/{bookingId}` | Get booking |
| `PUT` | `/bookings/{bookingId}` | Reschedule/update booking with full validation |
| `PATCH` | `/bookings/{bookingId}/status` | Change booking status (deferred until authorization policy is defined) |
| `DELETE` | `/bookings/{bookingId}` | Delete booking if deletion is part of the agreed workflow |
| `GET` | `/bookings/availability` | Check a resource/date/time range for conflicts |
| `GET` | `/bookings/details` | Read enriched booking records from `resource_booking_details` |

Availability query parameters should identify exactly one resource and a time window, for example:

```text
GET /api/v1/bookings/availability
    ?resourceType=Classroom
    &buildingName=Old%20Building
    &roomNumber=101
    &floorNumber=1
    &date=2026-11-20
    &startTime=10:00
    &endTime=11:00
```

For equipment, use `resourceType=Equipment` and `equipmentId`, and omit classroom fields.

The availability endpoint is advisory. The create/update operation must repeat the conflict check inside its transaction and rely on the database trigger as an additional guard.

#### Booking creation payload examples

Faculty-owned classroom booking:

```json
{
  "facultyId": 4,
  "resourceType": "Classroom",
  "roomNumber": "101",
  "buildingName": "Old Building",
  "floorNumber": 1,
  "bookingDate": "2026-11-20",
  "startTime": "10:00:00",
  "endTime": "11:00:00",
  "purpose": "Project review"
}
```

Club-member equipment booking:

```json
{
  "clubId": 2,
  "usn": "DEMO000002",
  "resourceType": "Equipment",
  "equipmentId": 3,
  "bookingDate": "2026-11-20",
  "startTime": "14:00:00",
  "endTime": "15:00:00",
  "purpose": "Club workshop"
}
```

These are illustrative payloads; IDs must refer to records that actually exist in the database.

#### Booking service rules

1. Require exactly one valid owner form.
2. For a faculty booking, verify the faculty record exists.
3. For a club booking, verify the `(club_id, usn)` membership exists. Consider requiring `membership_status = 'Active'` as an application policy; document this because the database FK itself does not enforce active status.
4. Require exactly one resource form based on `resource_type`.
5. Verify the classroom/equipment exists and is bookable. Decide and document whether statuses such as `Maintenance`, `Unavailable`, or `In Use` should block bookings; the schema does not itself enforce this policy.
6. Validate date/time and `end_time > start_time`.
7. Check conflicts for `Pending` and `Approved` bookings on the same date and resource.
8. Create/update inside a transaction. Preserve trigger enforcement.
9. Translate trigger conflict errors into HTTP `409 Conflict` with code `BOOKING_CONFLICT`.
10. When status changes to `Rejected` or `Cancelled`, the record no longer blocks future bookings under the current trigger rule.
11. When status changes from `Rejected`/`Cancelled` to `Pending`/`Approved`, run the conflict check again.
12. On update, exclude the booking being updated from its own conflict query.
13. Do not allow a client to bypass ownership/resource rules by sending conflicting fields; reject malformed payloads.

**Status policy:** The database enum permits `Pending`, `Approved`, `Rejected`, and `Cancelled`. The schema does not define which users may approve/reject/cancel. Implement authorization only after the project's roles/permissions are defined. Do not treat possession of a booking ID as permission to approve it.

### 5.10 Detail views

These views are read-only API sources. Do not attempt to insert, update, or delete through them.

| Method | Endpoint | SQL source |
|---|---|---|
| `GET` | `/club-memberships/details` | `club_members_details` |
| `GET` | `/bookings/details` | `resource_booking_details` |

Use these views for joined display data rather than duplicating joins in multiple controllers. Add filters/pagination as needed.

---

## 6. Suggested Java package structure

Adapt this to the existing codebase rather than creating duplicate packages.

```text
src/main/java/.../
├── config/
│   └── DatabaseConfig.java
├── controller/                 # or routes/
│   ├── StudentController.java
│   ├── FacultyController.java
│   ├── ClubController.java
│   ├── ClubMembershipController.java
│   ├── CourseController.java
│   ├── ClassroomController.java
│   ├── EquipmentController.java
│   ├── ActivityController.java
│   └── BookingController.java
├── service/
│   ├── StudentService.java
│   ├── FacultyService.java
│   ├── ClubService.java
│   ├── ClubMembershipService.java
│   ├── CourseService.java
│   ├── ClassroomService.java
│   ├── EquipmentService.java
│   ├── ActivityService.java
│   └── BookingService.java
├── repository/                 # or dao/
│   ├── StudentRepository.java
│   ├── FacultyRepository.java
│   ├── ClubRepository.java
│   ├── ClubMembershipRepository.java
│   ├── CourseRepository.java
│   ├── ClassroomRepository.java
│   ├── EquipmentRepository.java
│   ├── ActivityRepository.java
│   └── BookingRepository.java
├── model/                      # entities / DTOs
├── dto/
│   ├── request/
│   └── response/
└── exception/
    ├── GlobalExceptionHandler.java
    ├── NotFoundException.java
    ├── ConflictException.java
    └── ValidationException.java
```

Keep request DTOs separate from database entities. In particular, do not let clients set auto-generated IDs or fields that should be controlled by the service.

### Database connection

- Read host, port, database, username, and password from configuration/environment.
- Use a connection pool if the existing framework supports one.
- Use a least-privilege MySQL application account, not `root`.
- Close JDBC resources reliably (try-with-resources).
- Use transactions for booking operations and multi-step workflows.
- Never commit credentials to Git.

---

## 7. Authentication and authorization — scope gap

The supplied schema has no `users`, `roles`, `permissions`, password hashes, or login-session/token tables.

Therefore, the current database alone does **not** support a complete login/authentication feature. Do not store plaintext passwords in student/faculty records or pretend email is authentication.

Before implementing protected endpoints, decide whether authentication will be:
- handled by an existing external identity provider, or
- added through a separately designed user/account schema and migration.

After roles are defined, enforce authorization in the backend, especially for:
- creating and managing faculty/student records;
- changing club membership roles/status;
- managing classroom/equipment status;
- approving/rejecting/cancelling bookings.

Until then, implement the data API without inventing role names or permissions.

---

## 8. Database rules the API must preserve

| Database rule | API responsibility |
|---|---|
| Required student USN primary key | Validate missing/invalid USN and map duplicate to `409` |
| Unique student email | Validate and map duplicate to `409` |
| Unique faculty email | Validate and map duplicate to `409` |
| Unique club name | Validate and map duplicate to `409` |
| Composite membership PK | Reject duplicate membership |
| Classroom composite PK | Require all three key values |
| Equipment classroom FK | Validate classroom exists |
| Club coordinator/course faculty FK | Validate faculty ID or allow null |
| Activity organizer FK | Validate student USN or allow null |
| Booking owner CHECK | Require exactly one owner form |
| Booking resource CHECKs | Require correct fields for selected resource type |
| Booking membership FK | Require real club membership |
| Booking time CHECK | End must be later than start |
| Activity time CHECK | End must be later than start |
| Booking overlap triggers | Return `409` on overlap |
| Cascading club/student membership deletes | Explain/handle affected memberships |
| `ON DELETE SET NULL` coordinator/faculty refs | Return updated null relationship where relevant |

Do not duplicate every database constraint in frontend code and assume that is sufficient. Validate at the API boundary for good user feedback, while keeping database constraints as the final integrity guard.

---

## 9. Testing requirements

Create automated tests for every module and run integration tests against MySQL 8.0 using the actual schema.

### CRUD tests

For each resource:
- create valid record;
- retrieve by ID/key;
- list and filter;
- update;
- delete;
- request missing record and expect `404`;
- submit invalid required fields and expect `400`;
- submit duplicate unique values and expect `409`.

### Relationship tests

- Create a club with a valid faculty coordinator.
- Reject a nonexistent faculty coordinator.
- Add a student to a club.
- Reject a duplicate membership.
- Reject a membership for a nonexistent student or club.
- Add equipment to an existing classroom.
- Reject equipment assigned to a nonexistent classroom.
- Create a course with a faculty member and test faculty deletion behavior.
- Create an activity with an organizer and test invalid organizer IDs.

### Booking tests

At minimum test:

1. Valid faculty classroom booking.
2. Valid club-member equipment booking.
3. Reject faculty + club/student owner fields together.
4. Reject missing owner.
5. Reject club ID without USN and vice versa.
6. Reject booking by a student who is not a member of that club.
7. Reject classroom booking with equipment ID.
8. Reject equipment booking with classroom fields.
9. Reject end time equal to or earlier than start time.
10. Reject overlapping Pending booking.
11. Reject overlapping Approved booking.
12. Allow adjacent time slots.
13. Allow same time on a different resource.
14. Allow same resource on a different date.
15. Confirm Rejected and Cancelled bookings do not block a slot.
16. Confirm changing a Rejected/Cancelled booking back to Pending/Approved checks conflicts.
17. Confirm update does not conflict with itself.
18. Test two concurrent requests for the same resource and overlapping time; no more than one may succeed.
19. Test a database trigger error and verify the API returns `409`, not `500`.

### API contract tests

- JSON field names and date/time formats are stable.
- Error responses use the standard structure.
- Pagination behaves consistently.
- No SQL, credentials, stack traces, or sensitive internal details leak.
- API never exposes a raw JDBC connection or accepts SQL from a client.

---

## 10. Recommended implementation order

Implement in dependency order so foreign keys do not block development:

1. Database configuration and health check.
2. Shared DTOs, validation, exception mapping, and response conventions.
3. Students and faculty.
4. Clubs and courses.
5. Classrooms.
6. Club memberships.
7. Equipment.
8. Campus activities.
9. Booking repository and booking service (including transactions and trigger error translation).
10. Read-only detail-view endpoints.
11. Integration tests and API documentation (OpenAPI/Swagger if supported by the existing stack).

### Completion criteria

The task is complete only when:

- Every table-backed feature listed in this guide has its required API endpoints.
- Both SQL views are exposed as read-only endpoints.
- All primary/foreign/composite keys are handled correctly.
- Enum values match the database exactly.
- Validation and database errors map to consistent HTTP responses.
- Booking overlap logic is tested, including concurrent requests.
- No endpoint bypasses service/repository boundaries.
- Integration tests pass against MySQL 8.0.
- The frontend can perform all supported workflows through the API without direct database access.
- Any feature not represented by the schema (authentication, course enrollment, attendance, timetable, notifications, etc.) is clearly marked as out of scope until a schema/design decision is made.

---

## 11. Developer handoff / coding-agent instruction

**Task:** Inspect the existing Java API codebase and the `smart_campus_modified.sql` schema. Implement the API features in this guide inside the existing project. Do not create a parallel API project or replace working code without need.

Before editing:
1. Inspect the repository structure, build file, framework, current routes/controllers, database configuration, and existing coding conventions.
2. Compare existing API functionality against the endpoint list in this document.
3. Identify what already exists, what is incomplete, and what is missing.
4. Preserve working functionality and report any schema/code mismatch.

During implementation:
1. Implement missing models/entities, request/response DTOs, repositories/DAOs, services, and controllers/routes.
2. Use parameterized SQL or the existing ORM safely.
3. Implement validation and transaction handling.
4. Preserve all database constraints and the booking triggers.
5. Add tests for CRUD, relationships, error mapping, booking overlap, and concurrency.
6. Update API documentation and example requests.

At completion, report:
- files created/modified;
- endpoints implemented;
- features already present and reused;
- tests run and results;
- database setup/migration steps;
- any unresolved schema or product decisions.

**Do not claim the API is complete unless the code has been changed and the tests have actually passed.**
