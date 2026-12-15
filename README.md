# DevConnect Lab 01

**Group:** C  
**Repository:** https://github.com/piyushhdangii/DevConnect

DevConnect provides REST APIs for developer profiles and projects. The API accepts request DTOs and returns response DTOs; related records are represented by IDs rather than nested entities.

## Setup

Requirements: JDK 17 or newer, PostgreSQL, and the included Maven Wrapper.

1. Create a PostgreSQL database named `devconnectc` and a database user with permission to connect and create/update tables in the `public` schema. Hibernate uses `ddl-auto=update` to create/update the schema when the application starts.
2. Set database connection environment variables in PowerShell. The URL and username have local defaults; provide the password locally and do not commit it:

   ```powershell
   $env:DEVCONNECT_DB_URL = "jdbc:postgresql://localhost:5432/devconnectc"
   $env:DEVCONNECT_DB_USERNAME = "devconnect_c"
   $env:DEVCONNECT_DB_PASSWORD = "<your local PostgreSQL password>"
   .\mvnw.cmd spring-boot:run
   ```

   A database administrator can grant schema access with:

   ```sql
   GRANT USAGE, CREATE ON SCHEMA public TO devconnect_c;
   ```

3. The server listens on port `8080`. Base API URL: `http://localhost:8080/api/v1`.

### Skill data

There is no Skill management endpoint. Developer skills and project tech-stack entries use existing `skills.id` values. To prepare the Postman checks, seed or select a skill:

```sql
INSERT INTO skills(name, category)
VALUES ('Java', 'Language')
ON CONFLICT (name) DO NOTHING;

SELECT id, name FROM skills WHERE name = 'Java';
```

Set the returned ID as the collection's `skillId` variable and set `skillName` to `Java`.

## Endpoints

All routes are under `/api/v1`.

| Module | Method | Route | Result |
|---|---|---|---|
| Developers | GET | `/developers` | List developers (`200`, including an empty list) |
| Developers | GET | `/developers/{id}` | Retrieve a developer (`404` if missing) |
| Developers | GET | `/developers/search?skill={skill}` | Case-insensitive skill search |
| Developers | POST | `/developers` | Create a developer (`201`; duplicate email/phone returns `409`) |
| Developers | PUT | `/developers/{id}` | Replace editable developer fields (`404` if missing) |
| Developers | PATCH | `/developers/{id}` | Update supplied fields only (`404` if missing) |
| Projects | GET | `/projects` | List projects (`200`, including an empty list) |
| Projects | GET | `/projects/{projectId}` | Retrieve a project (`404` if missing) |
| Projects | GET | `/projects/search?skill={skill}` | Case-insensitive project skill search |
| Projects | GET | `/projects/developer/{developerId}` | Projects owned by or joined by a developer |
| Projects | POST | `/projects` | Create a project (`201`) |
| Projects | PUT | `/projects/{projectId}` | Replace editable project fields (`404` if missing) |
| Projects | PATCH | `/projects/{projectId}` | Update supplied fields only (`404` if missing) |

Empty search results return `200` with `[]`. Missing referenced developers or skills return `404`. Project titles are not unique in the current model, so duplicate titles are not treated as conflicts.

## DTO fields

### Developer

- **Create:** `name`, `email`, `phoneNumber`, `bio`, `yearsOfExperience`; optional `city`, `skillIds`, `linkedInUrl`, `githubUrl`.
- **PUT:** the same editable fields; `skillIds` is required. IDs and timestamps are server-controlled.
- **PATCH:** any subset of editable fields. Omitted fields stay unchanged. Explicit `null` clears optional fields (`city`, URLs, experience, or `skillIds`); null for `name`, `email`, `phoneNumber`, or `bio` is rejected.
- **Response:** `id`, `name`, `email`, `phoneNumber`, `bio`, `city`, `skillIds`, `linkedInUrl`, `githubUrl`, `yearsOfExperience`, `createdAt`, `updatedAt`.

`skillIds` contains IDs from the `skills` table. Email and phone number are unique.

### Project

- **Create:** `projectTitle`, `projectDescription`, `ownerId`; optional `skills`, `techStackIds`, `githubUrl`.
- **PUT:** `projectTitle`, `projectDescription`, `skills`, `ownerId`, `techStackIds`; optional `githubUrl`. This replaces the editable fields.
- **PATCH:** any subset of those fields. Omitted fields stay unchanged. Explicit `null` clears optional `githubUrl` or the `skills`/`techStackIds` collections; null for title, description, or owner is rejected.
- **Response:** `projectId`, `projectTitle`, `projectDescription`, `skills`, `ownerId`, `techStackIds`, `githubUrl`, `projectCreatedAt`.

Project `skills` is a list of searchable text labels. `techStackIds` and `ownerId` refer to database records. Creation timestamps and IDs are server-controlled.

## Verification

Import [`DevConnect.postman_collection.json`](./DevConnect.postman_collection.json) into Postman. Set `skillId` and `skillName`, then run the Developer and Project folders in order. The collection covers create/read/list, PUT, PATCH preservation, skill search with match/nonmatch, missing IDs/references, and duplicate Developer conflict. After restarting the app, run the **After fresh restart** folder to check persisted records.

Checks performed during implementation:

- Both modules' CRUD, search, status-code, relationship, and response DTO checks were exercised through HTTP requests.
- A fresh application instance loaded records written before its startup; direct SQL confirmed persisted field and relationship updates.
- The Project tech-stack update defect found during API testing was fixed by updating Hibernate-managed collections in place.
- `.\mvnw.cmd -q -Dtest=DevConnectApplicationTests test` passed: 2 tests, 0 failures. `git diff --check` passed.
- Tagged verification rows were removed after testing.

## Not included

- No Skill CRUD endpoint, project deletion endpoint, authentication, or pagination is part of this lab. Seed skills in PostgreSQL before testing skill-ID relationships.
- The repository changes are local until committed and pushed. Before submission, push the latest commit and make the GitHub repository public or grant the instructor access. Submit its URL through the [submission form](https://forms.gle/q7ZYxrNwAwsBNYpT9).
- Supply database credentials through environment variables. Rotate any database password previously committed in repository history before publishing; changing the current properties file does not erase older Git history.
