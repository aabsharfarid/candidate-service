# Candidate Service

A Spring Boot REST API for creating, viewing, updating, deleting, and searching candidate records. The application uses Java 21, Spring JDBC, and an H2 database.

See [Technical Design](docs/TECHNICAL_DESIGN.md) and [AI Usage](docs/AI_USAGE.md) for the project documentation.

## Prerequisites

- Java 21
- No separate Maven installation is needed; the project includes the Maven Wrapper.

## Run the application

From the project root, start the service with the Maven Wrapper:

```powershell
.\mvnw.cmd spring-boot:run
```

On macOS or Linux, use:

```shell
./mvnw spring-boot:run
```

The API is available at `http://localhost:8080`.

## Connect to the H2 database

With the application running, open the H2 Console at:

`http://localhost:8080/h2-console`

Use these connection settings:

- **JDBC URL:** `jdbc:h2:file:./data/candidatedb`
- **User Name:** `sa`
- **Password:** leave blank

The database file is stored under `./data` relative to the application working directory, so its data persists across restarts. The H2 Console is intended for local development and should not be exposed in production.

## API endpoints

| Method | Endpoint | Purpose |
| --- | --- | --- |
| `GET` | `/api/lookups/getStatuses` | List active candidate statuses; use a returned `id` as `statusId`. |
| `GET` | `/api/lookups/getSkills` | List active skills; use returned IDs in `skillIds`. |
| `POST` | `/api/candidates/addCandidate` | Create a candidate; returns `201` and a `candidateId`. |
| `GET` | `/api/candidates/getCandidate/{candidateId}` | Retrieve a candidate by ID. |
| `GET` | `/api/candidates/searchCandidates` | Search and filter candidates with query parameters. |
| `PUT` | `/api/candidates/updateCandidate/{candidateId}` | Update a candidate. |
| `DELETE` | `/api/candidates/deleteCandidate/{candidateId}` | Archive and delete a candidate. |

For `POST` and `PUT`, send JSON with `Content-Type: application/json`. Look up valid status and skill IDs first. Example create request (replace IDs with values returned by the lookup endpoints):

```json
{
  "firstName": "Ava",
  "lastName": "Sharma",
  "email": "ava.sharma@example.com",
  "phone": "9876543210",
  "currentTitle": "Java Developer",
  "yearsExperience": 5,
  "location": "London",
  "expectedSalary": 75000.00,
  "noticePeriodDays": 30,
  "summary": "Experienced Java developer with Spring Boot and SQL experience.",
  "statusId": 1,
  "skillIds": [1, 3]
}
```

Example search URL:

```text
http://localhost:8080/api/candidates/searchCandidates?q=ava&statusId=1&skillIds=1&skillIds=3&locations=London&page=0&size=10&sortBy=createdAt&sortDir=desc
```

For multiple `skillIds` or `locations`, repeat the query parameter. Delete the candidate last if following a create/read/update/delete walkthrough.

## Run tests

The automated suite has five tests, including the context-load check. The API tests cover lookup endpoints; candidate create, read, update, and archive/delete; whether updates retain or clear skills; filtered search and pagination; and validation, duplicate email, invalid status reference, and not-found errors. Tests use an in-memory H2 database, separate from the local file database. The latest run passed with five tests and zero failures or errors.


Run the automated tests on Windows with `.\mvnw.cmd test` or on macOS/Linux with `./mvnw test`.