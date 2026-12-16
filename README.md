# DevConnect API — Lab 01 (Group C)

**Group:** Group C (`DevConnectGroupC` starter)  
**Stack:** Java 17+, Spring Boot 4.1.2, Spring Web MVC, Spring Data JPA, PostgreSQL

---

## 1. Local Database & Application Setup

No database passwords or credentials are committed to this repository. Connection settings in [`src/main/resources/application.properties`](src/main/resources/application.properties) read environment variables:

- `DB_URL` (default: `jdbc:postgresql://localhost:5432/devconnectc`)
- `DB_USERNAME` (default: `devconnect_c`)
- `DB_PASSWORD` (default: empty)

### Step 1: Create PostgreSQL role & database
```sql
CREATE ROLE devconnect_c WITH LOGIN PASSWORD 'your_local_password';
CREATE DATABASE devconnectc OWNER devconnect_c;
\c devconnectc
GRANT ALL ON SCHEMA public TO devconnect_c;
```

### Step 2: Run the application
Using environment variables:
```bash
DB_PASSWORD=your_local_password ./mvnw spring-boot:run
```
Or copy [`src/main/resources/application-local.properties.example`](src/main/resources/application-local.properties.example) to `src/main/resources/application-local.properties` (gitignored) and run with `--spring.profiles.active=local`.

### Step 3: Run tests
```bash
DB_PASSWORD=your_local_password ./mvnw test
```

---

## 2. API Endpoints

### Health & Status
| Method | Path | Description | Status Codes |
|---|---|---|---|
| `GET` | `/health` | Basic liveness check | `200` |
| `GET` | `/api/v1/status` | Service metadata and timestamp | `200` |

### Developer Module (`/api/v1/developers`)
| Method | Path | Description | Status Codes |
|---|---|---|---|
| `POST` | `/api/v1/developers` | Create developer profile | `201`, `400`, `409` |
| `GET` | `/api/v1/developers` | List all developers | `200` |
| `GET` | `/api/v1/developers/{id}` | Retrieve developer by ID | `200`, `404` |
| `PUT` | `/api/v1/developers/{id}` | Full replacement of developer profile | `200`, `400`, `404`, `409` |
| `PATCH` | `/api/v1/developers/{id}` | Partial update of developer profile | `200`, `400`, `404`, `409` |
| `GET` | `/api/v1/developers/search?skill={skill}` | Case-insensitive search by skill name | `200`, `400` |

### Project Module (`/api/v1/projects`)
| Method | Path | Description | Status Codes |
|---|---|---|---|
| `POST` | `/api/v1/projects` | Create project with owner & optional members | `201`, `400`, `404`, `409` |
| `GET` | `/api/v1/projects` | List all projects | `200` |
| `GET` | `/api/v1/projects/{projectId}` | Retrieve project by ID | `200`, `404` |
| `PUT` | `/api/v1/projects/{projectId}` | Full replacement of project | `200`, `400`, `404`, `409` |
| `PATCH` | `/api/v1/projects/{projectId}` | Partial update of project | `200`, `400`, `404`, `409` |
| `GET` | `/api/v1/projects/search?skill={skill}` | Case-insensitive search by tech-stack skill | `200`, `400` |
| `GET` | `/api/v1/projects/developer/{developerId}` | Projects owned or joined by developer | `200`, `404` |

---

## 3. DTO Contracts & Update Semantics

### Developer DTOs
- **`CreateDeveloperRequest`** (`POST`) & **`ReplaceDeveloperRequest`** (`PUT`):
  - Required: `name`, `email` (unique), `phoneNumber` (unique), `bio`.
  - Optional: `city`, `skills` (`List<String>`), `yearsOfExperience` (`Double`, 0–60), `githubUrl`, `linkedInUrl`.
  - On `PUT`, omitted or `null` optional fields overwrite existing stored values (`null` / empty skills list).
- **`UpdateDeveloperRequest`** (`PATCH`):
  - Tracks which JSON keys were sent (`providedFields`).
  - **Omitted fields** remain unchanged.
  - **Explicit `null` on required fields** (`name`, `email`, `phoneNumber`, `bio`) returns `400 Bad Request`.
  - **Explicit `null` on optional nullable fields** (`city`, `yearsOfExperience`, `githubUrl`, `linkedInUrl`) clears them to `null`.
  - **Explicit `null` or `[]` on `skills`** clears the developer's skills.
- **`DeveloperResponse`**:
  - `id`, `name`, `email`, `phoneNumber`, `bio`, `city`, `skills` (`List<String>`), `yearsOfExperience`, `githubUrl`, `linkedInUrl`, `createdAt`, `updatedAt`, and bounded `ownedProjects` (`List<ProjectSummaryResponse>`: `projectId`, `projectTitle`, `gitHubUrl`).
  - Server-controlled fields (`id`, `createdAt`, `updatedAt`) are never accepted in request DTOs and are preserved on updates.

### Project DTOs
- **`CreateProjectRequest`** (`POST`) & **`ReplaceProjectRequest`** (`PUT`):
  - Required: `projectTitle`, `projectDescription`, `ownerId` (`Long`, resolved via `DeveloperRepository`).
  - Optional: `techStack` (`List<String>`), `gitHubUrl` (unique when non-blank), `members` (`List<{ developerId, role }>` where `role` is `ADMIN` | `MENTOR` | `MEMBER`, defaulting to `MEMBER`).
  - Conflict checks: duplicate `projectTitle` (case-insensitive) for the same `ownerId` (`409`), duplicate `gitHubUrl` (`409`), duplicate `developerId` in `members` (`409`).
- **`UpdateProjectRequest`** (`PATCH`):
  - **Omitted fields** remain unchanged.
  - **Explicit `null` on required fields** (`projectTitle`, `projectDescription`, `ownerId`) returns `400 Bad Request`.
  - **Explicit `null` on `gitHubUrl`** clears it to `null`.
  - **Explicit `null` or `[]` on `techStack` / `members`** clears the collection.
- **`ProjectResponse`**:
  - `projectId`, `projectTitle`, `projectDescription`, `techStack` (`List<String>`), `gitHubUrl`, bounded `owner` (`DeveloperSummaryResponse`: `id`, `name`, `email`, `githubUrl`), bounded `members` (`ProjectMemberResponse`: `developerId`, `developerName`, `role`, `joinedAt`), and server-controlled `projectCreatedAt`.

---

## 4. Verification Performed

1. **Automated Integration Tests (`DevConnectApiIntegrationTests`, `DevConnectApplicationTests`)**:
   - Verified `POST`, `GET` (all, by ID, unknown ID `404`), `PUT`, `PATCH` (omitted unchanged, explicit `null` handling), skill search (matching & non-matching), duplicate email/phone (`409`), duplicate project title per owner & duplicate `gitHubUrl` (`409`), unknown owner/developer (`404`), and projects-by-developer (`owner` + `member` with `DISTINCT` deduplication).
2. **Live HTTP + Restart Persistence Verification**:
   - Built and ran `DevConnect-0.0.1-SNAPSHOT.jar` against local PostgreSQL (`devconnectc`), executed end-to-end requests on all Developer and Project endpoints, stopped and restarted the server, and verified via `GET` requests that created and updated records survived the restart with valid DTO JSON responses.
3. **Postman Collection**:
   - Included in [`postman/DevConnect_Lab01.postman_collection.json`](postman/DevConnect_Lab01.postman_collection.json).
4. **Incomplete Work**:
   - None for the Lab 01 scope (all required Developer & Project endpoints, DTOs, services, mappers, JPA repositories, local PostgreSQL setup, tests, and Postman collection are complete).
