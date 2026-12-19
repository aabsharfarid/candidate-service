# AI Usage Documentation

## 1. Tools Used

- **Kiro (AI Assistant):** Used for design discussions, code generation, explanations, code review and identifying potential bugs.
- **Bruno:** Used to test REST APIs and verify expected responses.
- **Maven:** Used to compile the project and run automated tests.

## 2. How I Used AI

### 2.1 Design Discussion

Discussed different approaches for:

- Database table structure and relationships.
- Table naming conventions.
- Data types and database constraints.
- Pagination and dynamic search implementation.
- REST API design and HTTP status codes.
- Exception handling and transaction management.

I asked AI to explain alternatives and their trade-offs before finalizing the design.

### 2.2 Code Generation

Instead of asking AI to generate a generic candidate management application, I prepared a detailed specification covering:

- Database schema and SQL queries.
- DTOs and validation rules.
- DAO, Service and Controller responsibilities.
- API endpoints and expected responses.
- Error codes and exception handling.
- Search filters, sorting and pagination.

I used this specification to generate the application in smaller groups of files. This helped maintain consistency across layers and kept the implementation aligned with the intended design.

### 2.3 Code Review

Asked AI to review the complete codebase for:

- Unnecessary database calls.
- Potential SQL injection risks.
- Transaction management issues.
- Incorrect exception handling.
- Performance problems in search and pagination.
- Code duplication and unnecessary complexity.

### 2.4 Learning and Understanding

Used AI to explain implementation details that were unclear, particularly:

- NamedParameterJdbcTemplate and parameterized SQL.
- GeneratedKeyHolder for retrieving auto-generated IDs.
- Dynamic SQL filters.
- ResultSetExtractor and RowCallbackHandler.
- Batch inserts for candidate skills.
- Transaction rollback behaviour.
- Pagination and sorting implementation.

## 3. How I Validated AI Output

I treated AI-generated code as a draft rather than accepting it without verification.

Validation steps:

1. Compiled the application after completing each group of files.
2. Ran the application and checked API responses using Bruno.
3. Verified expected HTTP status codes and error messages.
4. Tested database changes directly using the H2 console.
5. Reviewed generated SQL, particularly dynamic filters and ORDER BY.
6. Ran Maven tests and checked that the application started successfully.
7. Verified unclear framework behaviour by running the application rather than relying only on AI explanations.

### API Validation Checklist

| Scenario | Expected result |
| --- | --- |
| Create candidate | 201 Created |
| Duplicate email | 409 Conflict |
| Unknown statusId | 400 Bad Request |
| Invalid fields | 400 with all validation messages |
| Unknown candidate ID | 404 Not Found |
| Update with empty skillIds | Existing skills cleared |
| Update with null skillIds | Existing skills retained |
| Invalid sortBy | 400 Bad Request |
| Invalid page or size | 400 Bad Request |
| Delete candidate | 204 No Content |
| Fetch deleted candidate | 404 Not Found |

## 4. Problems Found and Changes Made

### 4.1 Database Design: Lookup Tables

AI initially suggested keeping candidate statuses and skills as fixed values in application enums/constants.

I chose separate `candidate_status` and `skill` lookup tables instead.

**Reason:**

- Values can be added or modified without changing application code.
- Inactive values can be retired without affecting existing records.
- The frontend can fetch dropdown options through lookup APIs.
- Foreign keys maintain referential integrity.

### 4.2 Unnecessary Table / Design

AI suggested adding a separate `candidate_history` table to maintain candidate update history.

I did not include it because maintaining a complete version-by-version history was outside the assignment scope.

Instead, I kept `candidate_archive` to store identifying details when a candidate is deleted.

**Reason:** This satisfies the current archival requirement without introducing additional tables and complexity.

### 4.3 Unnecessary Database Calls

During code review, I focused on reducing unnecessary database round trips.

**Existence check:**

Instead of executing a SELECT before UPDATE to check whether a candidate exists, I used the UPDATE row count.

- If the updated row count is zero, the service throws `ResourceNotFoundException`.
- This avoids an additional SELECT query.

**Skills loading:**

Instead of fetching skills separately for every candidate in the search result, I used one `IN (:ids)` query to fetch skills for the entire page.

- Candidates are stored in a `LinkedHashMap`.
- Skills are attached to their corresponding candidates in memory.
- This avoids the N+1 query problem.

**Validation:** Tested updates with valid and invalid IDs and verified that search results returned the correct skills for multiple candidates.

### 4.4 Test Database Conflict

During testing, the application and test environment were using the same H2 file database.

This caused a file-locking conflict when tests ran while the application was active.

**Solution:**

- Added `src/test/resources/application.properties`.
- Configured a separate in-memory H2 database for tests.
- Kept the actual application database in file mode.

**Validation:** Ran tests while the application was running and verified that the actual application data remained untouched.

### 4.5 Incorrect AI Explanation About Validation

AI initially explained that using `@Valid` on a query-parameter object would throw `BindException`.

After running the application, I observed that Spring 6 threw `MethodArgumentNotValidException` for the validation scenario.

My existing global exception handler already handled this exception.

**Lesson:** Framework behaviour should be verified through actual execution rather than accepting explanations without testing.

## 5. AI Suggestions I Did Not Follow

### 5.1 Constructor Injection

AI recommended constructor injection instead of field injection using `@Autowired`.

I retained field injection for consistency with the implementation and to keep the assignment code straightforward.

I understand that constructor injection is generally preferred because it supports immutable dependencies through `final` fields and makes unit testing easier. I would prefer constructor injection in a larger production application.

### 5.2 Additional Exception Handlers

AI suggested adding handlers for malformed JSON and a generic catch-all 500 response.

I did not add them because they were outside the specified scope. Spring's default handling was acceptable for this assignment.

This is documented as a known limitation.

### 5.3 Email Normalization Before Validation

I considered trimming email addresses before validation.

However, validation currently runs before service-level normalization. Therefore, an email containing surrounding spaces is rejected rather than silently corrected.

I retained this behaviour to keep the validation flow explicit.

## 6. Decisions Made Together With AI

| Area | Alternatives considered | Final decision |
| --- | --- | --- |
| Lookup tables | Enum/constants vs database tables | Database lookup tables |
| Table naming | `candidate_status_LU` vs `candidate_status` | Plain table names |
| Salary datatype | Float/long vs BigDecimal | BigDecimal |
| Search API | GET vs POST | GET with query parameters |
| Pagination | OFFSET vs cursor pagination | OFFSET pagination |
| Database access | JPA vs JDBC | NamedParameterJdbcTemplate |
| Delete strategy | Soft delete vs archive and hard delete | Archive and hard delete |
| Skills loading | Query per candidate vs one IN query | One IN query per page |

These decisions were based on the assignment requirements, implementation complexity and expected usage.

## 7. Lessons Learned

1. AI is most useful when provided with a precise technical specification rather than a vague request.
2. Comparing alternatives with AI helped me understand the trade-offs behind design decisions.
3. Generated code still requires manual review, compilation and runtime testing.
4. Code review with AI helped identify opportunities to reduce database calls and improve query efficiency.
5. AI explanations are not always correct, especially regarding framework-specific behaviour.
6. Understanding the generated code is important because I should be able to explain and maintain every part of the implementation.

## 8. Conclusion

I used AI as a development assistant throughout the assignment, not as a replacement for technical decision-making.

I defined the requirements, discussed design alternatives, reviewed the generated implementation, made changes where necessary and validated the final behaviour through compilation, API testing and database verification.