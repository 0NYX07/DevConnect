# DevConnect API (Lab 01)

Group: Group B
Postman Collection: [DevConnect_Lab01.postman_collection.json](./DevConnect_Lab01.postman_collection.json)

## Setup & Database Configuration

1. Make sure PostgreSQL is running on `localhost:5432`.
2. Create the database and user:

```sql
CREATE DATABASE devconnect;
CREATE USER devconnect_user WITH PASSWORD 'your_password';
GRANT ALL PRIVILEGES ON DATABASE devconnect TO devconnect_user;
GRANT ALL ON SCHEMA public TO devconnect_user;
```

3. Provide database credentials locally using either environment variables or a gitignored `src/main/resources/application-local.properties` file:

```bash
export DB_URL=jdbc:postgresql://localhost:5432/devconnect
export DB_USERNAME=devconnect_user
export DB_PASSWORD=your_password
```

4. Build and run the application:

```bash
mvn test
mvn spring-boot:run
```

The server runs on `http://127.0.0.1:8000`.

## Endpoints

### Health
- `GET /health`
- `GET /api/v1/status`

### Developer (`/api/v1/developer`)
| Method | Endpoint | Description | Responses |
|---|---|---|---|
| `POST` | `/api/v1/developer` | Create a developer | `201`, `400`, `404`, `409` |
| `GET` | `/api/v1/developer` | List all developers | `200` |
| `GET` | `/api/v1/developer/{id}` | Get developer by ID | `200`, `404` |
| `PUT` | `/api/v1/developer/{id}` | Full update of developer | `200`, `400`, `404`, `409` |
| `PATCH` | `/api/v1/developer/{id}` | Partial update of developer | `200`, `400`, `404`, `409` |
| `GET` | `/api/v1/developer/search?skill=...` | Search developers by skill | `200` |

### Project (`/api/v1/project`)
| Method | Endpoint | Description | Responses |
|---|---|---|---|
| `POST` | `/api/v1/project` | Create a project | `201`, `400`, `404`, `409` |
| `GET` | `/api/v1/project` | List all projects | `200` |
| `GET` | `/api/v1/project/{id}` | Get project by ID | `200`, `404` |
| `PUT` | `/api/v1/project/{id}` | Full update of project | `200`, `400`, `404`, `409` |
| `PATCH` | `/api/v1/project/{id}` | Partial update of project | `200`, `400`, `404`, `409` |
| `GET` | `/api/v1/project/search?tech=...` (or `?skill=...`) | Search projects by skill | `200`, `400` |
| `GET` | `/api/v1/project/developer/{developerId}` | Get projects for a developer (owner or member) | `200`, `404` |

## DTOs & Update Behavior

### Developer DTOs
- `CreateDeveloperRequestDTO`: `name`, `email`, `phoneNumber`, `bio`, `city`, `linkedInURL`, `githubInURL`, `yearsOfExperience`, `skillIds`, `skills`.
- `UpdateDeveloperRequestDTO` (PUT): Replaces all editable fields; omitted optional fields (`city`, `linkedInURL`, `githubInURL`, `yearsOfExperience`, `skills`) are reset to null/empty while preserving `developerId`, `createdAt`, `ownedProjects`, and `enrolledProjects`.
- `PatchDeveloperRequestDTO` (PATCH): Updates only non-null fields. Omitted fields and explicit `null` values in JSON are ignored so existing DB values are preserved.
- `DeveloperResponseDTO`: `developerId`, `name`, `email`, `phoneNumber`, `bio`, `city`, `linkedInURL`, `githubInURL`, `yearsOfExperience`, `skills` (`skillsId`, `name`, `category`), `ownedProjects` (`projectId`, `title`, `status`), `enrolledProjects` (`projectId`, `title`, `status`, `memberRole`, `joinedAt`), `createdAt`, `updatedAt`.

### Project DTOs
- `CreateProjectRequestDTO`: `title`, `description`, `status` (defaults to `OPEN`), `ownerId`, `members` (`developerId`, `memberRole`). The owner is added as `OWNER` in `members` if not already provided.
- `UpdateProjectRequestDTO` (PUT): Replaces `title`, `description`, `status`, `ownerId`, and `members`, preserving `projectId` and `createdAt`.
- `PatchProjectRequestDTO` (PATCH): Updates only non-null fields. Omitted fields and explicit `null` values preserve existing DB values.
- `ProjectResponseDTO`: `projectId`, `title`, `description`, `status`, `owner` (`developerId`, `name`, `email`), `members` (`id`, `developerId`, `developerName`, `memberRole`, `joinedAt`), `createdAt`, `updatedAt`.

## Verification

Tested against local PostgreSQL (`devconnect`) on `http://127.0.0.1:8000` using the Postman endpoints:
- `mvn test` passes and Hibernate creates `developers`, `skills`, `developer_skills`, `projects`, and `project_members`.
- Developer module: tested create (`201`), duplicate email/phone (`409`), missing fields (`400`), unknown skill ID (`404`), get all/by ID/unknown ID (`200`/`404`), PUT full update, PATCH partial update with omitted and explicit `null` fields, and skill search (matching and non-matching).
- Project module: tested create (`201`), duplicate title/member (`409`), unknown owner (`404`), get all/by ID/unknown ID (`200`/`404`), PUT full update, PATCH partial update, skill search via `?tech=` and `?skill=`, and projects by developer ID (owner, member, developer with no projects, unknown developer ID `404`).
- Restart persistence: stopped and restarted the application and confirmed all stored developers and projects remained persisted without recursive JSON output.

Note: Bean Validation (`@Valid`), `@RestControllerAdvice` global exception handling, authentication, and pagination are not included as they are outside Lab 01 scope.
