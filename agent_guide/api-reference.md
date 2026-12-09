# Smart Campus Management API Reference

This document describes the Spring Boot API currently implemented in `backend`.
The SQL schema in [`../database/smart_campus.sql`](../database/smart_campus.sql)
is the data contract. All routes use the `/api` prefix and JSON request/response
bodies unless noted otherwise.

## Conventions

- List endpoints return a JSON array. Lists are currently unpaginated and do
  not support filters.
- Successful `POST` requests return `201 Created` with the created record.
- Successful reads and updates return `200 OK`.
- Successful deletes return `204 No Content` with an empty body.
- Dates use `YYYY-MM-DD`; times use `HH:mm:ss`.
- JSON property names are camelCase and correspond to the SQL columns shown
  below.
- Auto-generated IDs are assigned by the database. USN, course code, and
  composite keys are supplied by the caller.
- The API does not currently implement authentication or authorization.

### Error response

Handled errors use this shape:

```json
{
  "error": {
    "code": "NOT_FOUND",
    "message": "Student not found.",
    "details": []
  }
}
```

| HTTP status | Codes | Meaning |
|---|---|---|
| `400 Bad Request` | `INVALID_INPUT`, `INVALID_JSON` | Invalid field, enum, date/time, or JSON |
| `404 Not Found` | `NOT_FOUND` | Requested record does not exist |
| `409 Conflict` | `CONFLICT`, `DATA_CONFLICT` | Duplicate, foreign-key, check-constraint, or booking conflict |

Unexpected errors are handled by Spring Boot's default error handling.

## Access points

### Local and LAN access

The API enables CORS for localhost and common private-LAN frontend origins.
Start the backend on the host machine and use
`http://<host-lan-ip>:8080/api` from another device on the same network. The
frontend dev server must also listen on the host's network interface (often
configured with a `--host 0.0.0.0` option), and the host firewall must allow
the frontend and backend ports.

The default allowed origins cover `localhost`, `127.0.0.1`, `192.168.x.x`,
`10.x.x.x`, and `.local` hostnames over HTTP. To use a different frontend
origin or port, set `CORS_ALLOWED_ORIGIN_PATTERNS` to a comma-separated list
of Spring origin patterns, for example:

```text
CORS_ALLOWED_ORIGIN_PATTERNS=http://localhost:*,http://192.168.1.25:5173
```

CORS controls which browser origins may read API responses; it does not
provide authentication or prevent direct network access. Do not expose this
unauthenticated API to an untrusted network.

### Students

| Method | Path | Data/action |
|---|---|---|
| `GET` | `/api/students` | List students |
| `POST` | `/api/students` | Create a student |
| `GET` | `/api/students/{usn}` | Get a student by primary-key USN |
| `PUT` | `/api/students/{usn}` | Replace student fields; the path USN is authoritative |
| `PATCH` | `/api/students/{usn}` | Partially update `fullName`, `email`, `phoneNo`, `department`, or `yearOfStudy` |
| `DELETE` | `/api/students/{usn}` | Delete a student |
| `GET` | `/api/students/{usn}/clubs` | List that student's club memberships |

`usn` is required and is the `students` table primary key. `yearOfStudy`, when
provided, must be 1–4. A phone number is a string so leading zeroes are retained.

### Faculty

| Method | Path | Data/action |
|---|---|---|
| `GET` | `/api/faculty` | List faculty |
| `POST` | `/api/faculty` | Create faculty; generated `facultyId` is ignored in the request |
| `GET` | `/api/faculty/{facultyId}` | Get faculty |
| `PUT` | `/api/faculty/{facultyId}` | Replace faculty fields |
| `DELETE` | `/api/faculty/{facultyId}` | Delete faculty; linked coordinator/course references become null per schema |

### Clubs

| Method | Path | Data/action |
|---|---|---|
| `GET` | `/api/clubs` | List clubs |
| `POST` | `/api/clubs` | Create a club; defaults `status` to `Active` |
| `GET` | `/api/clubs/{clubId}` | Get a club |
| `PUT` | `/api/clubs/{clubId}` | Replace club fields |
| `PATCH` | `/api/clubs/{clubId}/status` | Change status to `Active` or `Inactive`; body: `{"status":"Inactive"}` |
| `DELETE` | `/api/clubs/{clubId}` | Delete a club and its memberships, subject to booking foreign keys |

### Club memberships

The membership key is `(clubId, usn)`.

| Method | Path | Data/action |
|---|---|---|
| `GET` | `/api/club-memberships` | List raw membership records |
| `GET` | `/api/club-memberships/details` | List enriched records from `club_members_details` |
| `GET` | `/api/club-memberships/details/{clubId}/{usn}` | Get one enriched membership record |
| `POST` | `/api/clubs/{clubId}/members` | Add a student to a club; `clubId` comes from the path |
| `GET` | `/api/clubs/{clubId}/members` | List a club's memberships |
| `GET` | `/api/clubs/{clubId}/members/{usn}` | Get one membership |
| `PUT` | `/api/clubs/{clubId}/members/{usn}` | Replace membership fields; path keys are authoritative |
| `DELETE` | `/api/clubs/{clubId}/members/{usn}` | Remove a membership |

Creating a membership requires an existing club and student USN. Duplicate
memberships return `409 Conflict`. New memberships default to `Active`.

### Courses

| Method | Path | Data/action |
|---|---|---|
| `GET` | `/api/courses` | List courses |
| `POST` | `/api/courses` | Create a course |
| `GET` | `/api/courses/{courseCode}` | Get a course |
| `PUT` | `/api/courses/{courseCode}` | Replace course fields |
| `DELETE` | `/api/courses/{courseCode}` | Delete a course |

Course codes are caller-supplied primary keys. Credits must be positive; a
supplied `facultyId` must exist.

### Classrooms

The classroom key consists of all three path fields; `roomNumber` alone is not
unique. Path order is building, floor, room.

| Method | Path | Data/action |
|---|---|---|
| `GET` | `/api/classrooms` | List classrooms |
| `POST` | `/api/classrooms` | Create a classroom; defaults status to `Available` |
| `GET` | `/api/classrooms/{buildingName}/{floorNumber}/{roomNumber}` | Get a classroom |
| `PUT` | `/api/classrooms/{buildingName}/{floorNumber}/{roomNumber}` | Replace classroom fields |
| `PATCH` | `/api/classrooms/{buildingName}/{floorNumber}/{roomNumber}/status` | Set status to `Available`, `Unavailable`, or `Maintenance` |
| `DELETE` | `/api/classrooms/{buildingName}/{floorNumber}/{roomNumber}` | Delete a classroom if no dependent records prevent it |

`buildingName` must be `Old Building` or `New Building`; floor is zero or
greater and capacity is positive. Encode spaces in path segments (for example,
`Old%20Building`).

### Equipment

| Method | Path | Data/action |
|---|---|---|
| `GET` | `/api/equipment` | List equipment |
| `POST` | `/api/equipment` | Create equipment; generated `equipmentId` is ignored and status defaults to `Available` |
| `GET` | `/api/equipment/{equipmentId}` | Get equipment |
| `PUT` | `/api/equipment/{equipmentId}` | Replace equipment fields |
| `PATCH` | `/api/equipment/{equipmentId}/status` | Set status to `Available`, `In Use`, `Maintenance`, or `Unavailable` |
| `DELETE` | `/api/equipment/{equipmentId}` | Delete equipment if no booking references it |

Equipment must reference a classroom by `buildingName`, `floorNumber`, and
`roomNumber`.

### Campus activities

| Method | Path | Data/action |
|---|---|---|
| `GET` | `/api/activities` | List activities |
| `POST` | `/api/activities` | Create an activity; generated `activityId` is ignored and status defaults to `Scheduled` |
| `GET` | `/api/activities/{activityId}` | Get an activity |
| `PUT` | `/api/activities/{activityId}` | Replace activity fields |
| `PATCH` | `/api/activities/{activityId}/status` | Set status to `Scheduled`, `Ongoing`, `Completed`, or `Cancelled` |
| `DELETE` | `/api/activities/{activityId}` | Delete an activity |

`endTime` must be later than `startTime`. A supplied `organizerUsn` must
identify a student.

### Resource bookings

| Method | Path | Data/action |
|---|---|---|
| `GET` | `/api/bookings` | List raw booking records |
| `POST` | `/api/bookings` | Create a `Pending` booking; generated `bookingId` is ignored |
| `GET` | `/api/bookings/{bookingId}` | Get a booking |
| `PUT` | `/api/bookings/{bookingId}` | Replace booking details; booking status cannot be changed through this route |
| `DELETE` | `/api/bookings/{bookingId}` | Delete a booking |
| `GET` | `/api/bookings/availability` | Check whether a resource/time range is available |
| `GET` | `/api/bookings/details` | List enriched records from `resource_booking_details` |
| `GET` | `/api/bookings/details/{bookingId}` | Get one enriched booking record |

Availability query parameters:

- Classroom: `resourceType=Classroom`, `roomNumber`, `buildingName`,
  `floorNumber`, `date`, `startTime`, and `endTime`.
- Equipment: `resourceType=Equipment`, `equipmentId`, `date`, `startTime`,
  and `endTime`.

Example:

```text
GET /api/bookings/availability?resourceType=Classroom&buildingName=Old%20Building&roomNumber=101&floorNumber=1&date=2026-11-20&startTime=10:00:00&endTime=11:00:00
```

Response: `{"available":true}` or `{"available":false}`. Availability is
advisory; create/update rechecks conflicts, and the database trigger is the
final overlap guard.

Booking creation requires exactly one owner:

- Faculty: `facultyId` set; `clubId` and `usn` omitted.
- Club member: `clubId` and `usn` set; `facultyId` omitted, and the membership
  must exist.

Choose exactly one resource form:

- Classroom: provide `roomNumber`, `buildingName`, and `floorNumber`; omit
  `equipmentId`.
- Equipment: provide `equipmentId`; omit all classroom fields.

`endTime` must be later than `startTime`. Pending and approved bookings cannot
overlap the same resource on the same date; adjacent time ranges are allowed.

There is no booking status-change endpoint yet. The project schema has no
authentication/authorization policy for approving, rejecting, or cancelling
bookings; the current `PUT` endpoint rejects attempts to change status.

## JSON data structures

JPA entities are returned directly as JSON. Foreign keys are represented by
their scalar IDs/USNs, not nested records.

| Resource | JSON properties |
|---|---|
| Student | `usn`, `fullName`, `email`, `phoneNo`, `department`, `yearOfStudy` |
| Faculty | `facultyId`, `fullName`, `email`, `phoneNo`, `department`, `designation` |
| Club | `clubId`, `clubName`, `clubCategory`, `description`, `facultyCoordinatorId`, `establishedDate`, `status` |
| Club member | `clubId`, `usn`, `role`, `joinedDate`, `membershipStatus`, `responsibilities` |
| Course | `courseCode`, `courseName`, `department`, `credits`, `facultyId` |
| Classroom | `roomNumber`, `buildingName`, `floorNumber`, `capacity`, `roomType`, `status`, `description` |
| Equipment | `equipmentId`, `equipmentName`, `equipmentType`, `buildingName`, `roomNumber`, `floorNumber`, `status`, `description` |
| Campus activity | `activityId`, `activityName`, `activityType`, `description`, `activityDate`, `startTime`, `endTime`, `location`, `status`, `organizerUsn` |
| Resource booking | `bookingId`, `facultyId`, `clubId`, `usn`, `resourceType`, `roomNumber`, `buildingName`, `floorNumber`, `equipmentId`, `bookingDate`, `startTime`, `endTime`, `purpose`, `bookingStatus` |

### Read-only view data

`GET /api/club-memberships/details` returns `club_members_details` rows with:
`clubId`, `clubName`, `usn`, `studentName`, `role`, `joinedDate`,
`membershipStatus`, and `responsibilities`.

`GET /api/bookings/details` returns `resource_booking_details` rows with:
`bookingId`, `bookedBy`, `facultyName`, `clubName`, `usn`, `studentName`,
`resourceType`, classroom/equipment identifiers, `bookingDate`, `startTime`,
`endTime`, `purpose`, and `bookingStatus`.

Both views are read-only and have no create, update, or delete endpoints.

## Request examples

Create a student:

```json
{
  "usn": "DEMO000001",
  "fullName": "Aarav Sharma",
  "email": "aarav.sharma@example.com",
  "phoneNo": "9876543210",
  "department": "Computer Science",
  "yearOfStudy": 2
}
```

Add a club member (`clubId` is supplied in the URL):

```json
{
  "usn": "DEMO000001",
  "role": "Member",
  "joinedDate": "2026-11-20",
  "membershipStatus": "Active",
  "responsibilities": "Event support"
}
```

Create a faculty-owned classroom booking:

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

## Current limitations

- Authentication and authorization are not implemented.
- Booking status transitions are deferred until an authorization policy is
  defined.
- List endpoints are not paginated or filterable yet.
- Course enrollment is not represented in the SQL schema and is not exposed.
- Run the SQL setup in `database/smart_campus.sql` before using the API. Existing
  tables are not migrated automatically by its `CREATE TABLE IF NOT EXISTS`
  statements.
