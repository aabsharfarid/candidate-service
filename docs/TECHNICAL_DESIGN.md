# Candidate Service — Technical Design

## Purpose and scope

Candidate Service is a Java REST API for managing candidate profiles and searching them by common recruitment criteria.
This document describes the current implementation and separates implemented behavior from possible future work. See [README.md](../README.md) for prerequisites, run instructions, database settings, API endpoints, and example requests.

## Architecture

The application uses a layered design:

```text
HTTP clients
    ↓
Spring MVC controllers
    ↓
Service layer (use cases and transactions)
    ↓
DAO layer (NamedParameterJdbcTemplate and SQL)
    ↓
H2 database
```

- **Controllers** expose candidate and lookup endpoints and translate HTTP requests into service calls. Request bodies are validated at the boundary.
- **Services** implement the use cases. Candidate create, update, and archive/delete operations are transactional so candidate and skill changes succeed or roll back together. The service normalizes names and email addresses and owns not-found behavior.
- **DAOs** use `NamedParameterJdbcTemplate` and explicit SQL. This keeps persistence behavior visible and avoids ORM-generated queries. `CandidateQueries` centralizes the SQL statements.
- **Models** separate validated incoming requests, search criteria, candidate responses, and compact status/skill lookup responses.
- **Exception handling** is centralized in `GlobalExceptionHandler`, which returns a consistent error response and logs validation, conflict, invalid-reference, and not-found cases.

## API surface

| Method | Endpoint | Behavior |
| --- | --- | --- |
| `GET` | `/api/lookups/getStatuses` | Lists active statuses. |
| `GET` | `/api/lookups/getSkills` | Lists active skills. |
| `POST` | `/api/candidates/addCandidate` | Creates a candidate and optional skill links; returns `201` with the new ID. |
| `GET` | `/api/candidates/getCandidate/{candidateId}` | Returns a candidate, status, and skills; returns `404` if absent. |
| `GET` | `/api/candidates/searchCandidates` | Searches and pages candidates using query parameters. |
| `PUT` | `/api/candidates/updateCandidate/{candidateId}` | Replaces candidate fields; a null `skillIds` leaves skills unchanged, while an empty list clears them. |
| `DELETE` | `/api/candidates/deleteCandidate/{candidateId}` | Copies a small set of identifying fields to the archive table, deletes the active record, and returns `204`. |

Search supports free-text matching across first name, last name, email, current title, and summary; status; skills; locations; experience and salary bounds; and a maximum notice period. When multiple skill IDs are supplied, a candidate must have all distinct requested skills. Sorting is restricted to an allowlist, page size is limited to 100, and candidate ID is a secondary sort key for deterministic page ordering. Skill details for search results are loaded in a single follow-up query rather than one query per candidate.

## Data and persistence

The application uses H2 in file mode for local/demo persistence (`./data/candidatedb`). `schema.sql` defines:

- `candidate`, including contact/profile fields, status, timestamps, and constraints for unique email, experience, salary, and notice-period ranges.
- `candidate_status` and `skill` lookup tables, each with a unique business key and active flag.
- `candidate_skill`, a many-to-many link table with foreign keys and cascade deletion from candidate.
- `candidate_archive`, which stores the candidate ID, name, email, phone, and archive time when the delete endpoint is used.

Indexes cover candidate status, location, experience, salary, and skill links. `data.sql` uses H2 `MERGE` statements to seed the standard statuses and skills. SQL initialization is configured to run at every startup. The database, H2 console, and schema/data scripts are intended for this development/demo setup; this is not a production database migration strategy.

## Validation and error behavior

Candidate request DTOs validate required names, email format and length, phone format, numeric ranges, and field lengths. Search criteria validate text/list bounds, pagination, and sort options. The database independently enforces important constraints such as unique email and valid foreign-key references.

The API maps validation failures to `400 VALIDATION_FAILED`, duplicate keys to `409 DUPLICATE_EMAIL`, invalid data references to `400 INVALID_REFERENCE`, and missing candidates to `404 NOT_FOUND`. Error responses include a timestamp, HTTP status, error code, message, details, and request path. Unexpected errors are not given a custom handler in the current implementation.

## Design choices and trade-offs

- **JDBC over an ORM:** explicit SQL is straightforward for this compact service and makes the search filters, joins, and pagination visible. It also means SQL mapping and database portability require care as the application grows.
- **H2 file database:** keeps local setup simple and persists data across restarts. It is not a substitute for a managed production database, backups, access controls, or operational monitoring.
- **Offset pagination:** simple for a small/demo dataset. Large offsets become increasingly expensive and concurrent writes can shift results between pages.
- **Archive plus delete:** preserves a limited audit snapshot while removing the active candidate and its skills. It is not a full audit history or a complete backup of every profile field.
- **Personal data:** candidate contact details are sensitive. The current sample does not implement authentication/authorization, transport policy, data-retention controls, or role-based access; it should only be exposed in a trusted local environment until these are designed and added.

## Testing status

The automated suite contains five tests: the Spring context-load check and focused MockMvc integration tests for lookup endpoints, candidate CRUD and archive behavior, skill update semantics, filtered search and pagination, validation failures, duplicate email, invalid status references, and missing candidates. Tests use an in-memory H2 database and clean up candidate records between cases. The suite passed with five tests and zero failures or errors using the command in [README.md](../README.md). These tests do not cover persistence across application restarts or every possible search-filter combination.

## Evolution for significantly more users and records

The current implementation is intentionally a small single-service application. A practical growth path would be:

1. Move to a production relational database with managed backups, connection pooling, and separate development/test/production configuration. Use versioned migrations such as Flyway instead of re-running schema creation scripts as the long-term schema management mechanism.
2. Keep the web/service/DAO boundaries, but review query plans with representative data. Add or adjust indexes based on measured filter and sort workloads, and consider a dedicated search engine only if database search cannot meet relevance or latency requirements.
3. Replace deep offset paging with cursor/keyset pagination for large result sets, while preserving deterministic ordering. Consider combining or snapshotting count and page queries if consistent totals are important under concurrent updates.
4. Run multiple stateless application instances behind a load balancer. Add production-grade authentication and authorization, rate limiting, secret management, structured logs, metrics, tracing, and alerts; disable or tightly restrict the H2 console.
5. Add load, concurrency, and database performance tests alongside integration tests, then use measured bottlenecks to decide whether caching lookup data or introducing asynchronous workflows is justified.

These are recommendations for a larger deployment, not features implemented in this project.