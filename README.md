# DevConnect API — Lab 01 (Group C)

- **Group:** Group C
- **Starter Repository:** `https://github.com/ayushsharmasst/DevConnectGroupC`
- **Submitted Repository:** `https://github.com/syntax-santhosh/springboot-lab`

## 1. Setup & Database Instructions

### Prerequisites
- Java 17+ (verified with JDK 26 targeting Java 17)
- Maven Wrapper (`./mvnw` / `.\mvnw.cmd`)
- PostgreSQL 14+ (verified on PostgreSQL 19)

### Local Database Setup
1. Create a PostgreSQL user and database (example):
   ```sql
   CREATE USER devconnect_c WITH PASSWORD '<your_password>';
   CREATE DATABASE devconnectc OWNER devconnect_c;
   ```
2. Provide database connection details locally **without committing credentials**:
   - **Option A — Environment variables:**
     ```powershell
     $env:DB_URL="jdbc:postgresql://localhost:5432/devconnectc"
     $env:DB_USERNAME="devconnect_c"
     $env:DB_PASSWORD="<your_password>"
     .\mvnw.cmd spring-boot:run
     ```
   - **Option B — Gitignored `src/main/resources/application-local.properties`:**
     ```properties
     spring.datasource.url=jdbc:postgresql://localhost:5432/devconnectc
     spring.datasource.username=devconnect_c
     spring.datasource.password=<your_password>
     ```
     Run with:
     ```powershell
     $env:SPRING_PROFILES_ACTIVE="local"
     .\mvnw.cmd spring-boot:run
     ```
3. Run tests:
   ```powershell
   $env:SPRING_PROFILES_ACTIVE="local"
   .\mvnw.cmd test
   ```

Hibernate (`spring.jpa.hibernate.ddl-auto=update`) creates and updates the PostgreSQL tables (`developers`, `skills`, `developer_skills`, `projects`, `project_skills`, `project_tech_stack`, `project_members`) automatically on startup.

---

## 2. API Endpoints

### Health & Status
| Method | Path | Description | Status Codes |
|---|---|---|---|
| `GET` | `/health` | Basic liveness check | `200 OK` |
| `GET` | `/api/v1/status` | Service status metadata | `200 OK` |

### Developer Module (`/api/v1/developers`)
| Method | Path | Description | Status Codes |
|---|---|---|---|
| `POST` | `/api/v1/developers` | Create a developer profile | `201 Created`, `400 Bad Request`, `409 Conflict` |
| `GET` | `/api/v1/developers` | List all developers | `200 OK` |
| `GET` | `/api/v1/developers/{id}` | Get developer by ID | `200 OK`, `404 Not Found` |
| `GET` | `/api/v1/developers/search?skill={skill}&name={name}` | Search developers by skill (case-insensitive) and optional name | `200 OK`, `400 Bad Request` |
| `PUT` | `/api/v1/developers/{id}` | Full replacement update of a developer profile | `200 OK`, `400 Bad Request`, `404 Not Found`, `409 Conflict` |
| `PATCH` | `/api/v1/developers/{id}` | Partial update of a developer profile | `200 OK`, `400 Bad Request`, `404 Not Found`, `409 Conflict` |

### Project Module (`/api/v1/projects`)
| Method | Path | Description | Status Codes |
|---|---|---|---|
| `POST` | `/api/v1/projects` | Create a project | `201 Created`, `400 Bad Request`, `404 Not Found` (missing owner/member), `409 Conflict` |
| `GET` | `/api/v1/projects` | List all projects | `200 OK` |
| `GET` | `/api/v1/projects/{projectId}` | Get project by ID | `200 OK`, `404 Not Found` |
| `GET` | `/api/v1/projects/search?skill={skill}` | Search projects by skill across `techStack` and `skills` (case-insensitive, distinct) | `200 OK`, `400 Bad Request` |
| `GET` | `/api/v1/projects/developer/{developerId}` | List distinct projects where developer is owner or member | `200 OK`, `404 Not Found` (unknown `developerId`) |
| `PUT` | `/api/v1/projects/{projectId}` | Full replacement update of a project | `200 OK`, `400 Bad Request`, `404 Not Found`, `409 Conflict` |
| `PATCH` | `/api/v1/projects/{projectId}` | Partial update of a project | `200 OK`, `400 Bad Request`, `404 Not Found`, `409 Conflict` |

---

## 3. DTO Contracts & Update Semantics

### Developer DTOs
- **`CreateDeveloperRequest` / `UpdateDeveloperRequest`**
  - `name` (`String`, required)
  - `email` (`String`, required, unique)
  - `phoneNumber` (`String`, required, unique)
  - `bio` (`String`, required)
  - `city` (`String`, optional)
  - `yearsOfExperience` (`Double`, optional)
  - `githubUrl` (`String`, optional)
  - `linkedInUrl` (`String`, optional)
  - `skills` (`List<String>`, optional — resolved/created in `skills` table)
- **`PatchDeveloperRequest`**
  - Same mutable fields, tracking presence via setter invocation:
    - **Omitted fields** remain unchanged.
    - **Explicit `null`** clears optional nullable fields (`city`, `yearsOfExperience`, `githubUrl`, `linkedInUrl`, `skills`).
    - **Explicit `null` or blank** on required fields (`name`, `email`, `phoneNumber`, `bio`) is rejected with `400 Bad Request`.
- **`DeveloperResponse`**
  - `id`, `name`, `email`, `phoneNumber`, `bio`, `city`, `yearsOfExperience`, `githubUrl`, `linkedInUrl`, `skills` (`List<String>`), `ownedProjects` (bounded `OwnedProjectSummary`: `projectId`, `projectTitle`), `joinedProjects` (bounded `JoinedProjectSummary`: `projectId`, `projectTitle`, `role`), `createdAt`, `updatedAt`.
  - Server-controlled fields (`id`, `createdAt`, `updatedAt`) cannot be overwritten by clients.

### Project DTOs
- **`CreateProjectRequest` / `UpdateProjectRequest`**
  - `projectTitle` (`String`, required, unique per owner case-insensitively)
  - `projectDescription` (`String`, required)
  - `ownerId` (`Long`, required — resolved via `DeveloperRepository`)
  - `gitHubUrl` (`String`, optional)
  - `skills` (`List<String>`, optional — stored in `project_skills`)
  - `techStack` (`List<String>`, optional — resolved to `Skill` entities in `project_tech_stack`)
  - `members` (`List<ProjectMemberRequest>`, optional — `{ developerId, role }` where `role` is `ADMIN | MENTOR | MEMBER`, defaulting to `MEMBER`)
- **`PatchProjectRequest`**
  - **Omitted fields** remain unchanged.
  - **Explicit `null`** clears optional fields (`gitHubUrl`, `skills`, `techStack`, `members`).
  - **Explicit `null` or blank** on required fields (`projectTitle`, `projectDescription`, `ownerId`) is rejected with `400 Bad Request`.
- **`ProjectResponse`**
  - `projectId`, `projectTitle`, `projectDescription`, `gitHubUrl`, `owner` (bounded `OwnerSummary`: `id`, `name`, `email`), `skills`, `techStack`, `members` (bounded `MemberSummary`: `developerId`, `developerName`, `role`, `joinedAt`), `projectCreatedAt`.

---

## 4. Postman Collection & Verification Checks

- **Postman Collection:** [`postman/DevConnect_Lab01.postman_collection.json`](postman/DevConnect_Lab01.postman_collection.json)
- **Checks Performed against PostgreSQL 19 (`devconnect_santosh`):**
  1. `.\mvnw.cmd test` (`DevConnectApplicationTests.contextLoads`) passed cleanly and created all PostgreSQL tables and constraints.
  2. Verified `POST` create (`201`), `GET` by ID (`200`), `GET` list (`200`), `PUT` full update (`200`), and `PATCH` partial update (`200`) for both `Developer` and `Project`.
  3. Verified `PATCH` preserves omitted fields, clears optional fields on explicit `null`, and rejects explicit `null` on required fields (`400`).
  4. Verified case-insensitive skill search with matching and non-matching skills (`200` with results or `[]`), and `GET /api/v1/projects/developer/{developerId}` for both owner and member relationships.
  5. Verified unknown IDs (`404`), duplicate developer email/phone (`409`), duplicate project title per owner (`409`), and missing required fields (`400`).
  6. Restarted the Spring Boot process and verified all created/updated records persisted in PostgreSQL and returned clean non-recursive DTO JSON.

## 5. Incomplete Work
- None. All required endpoints, DTOs, service logic, and repository queries for both Developer and Project modules are complete and verified.
