# TaskFlow

TaskFlow is a full-stack task tracker with a React/TypeScript client and a Kotlin/Spring Boot REST API. Users can register or sign in, create projects, and manage each project's tasks in a Kanban-style board. The API scopes project and task operations to the authenticated owner.

## Contents

- [Features](#features)
- [Technology](#technology)
- [Run with Docker Compose](#run-with-docker-compose-recommended)
- [Run locally without Docker](#run-locally-without-docker)
- [Demo account and seed data](#demo-account-and-seed-data)
- [Using the app](#using-the-app)
- [REST API](#rest-api)
- [Tests](#tests)
- [Configuration and security](#configuration-and-security)
- [Project layout](#project-layout)
- [Troubleshooting](#troubleshooting)

## Features

- Email/password registration and login; authenticated API calls use JWT bearer tokens.
- User-owned projects with names and optional descriptions.
- Task creation, editing, status changes, and deletion.
- Task status (`TODO`, `IN_PROGRESS`, `DONE`), priority (`LOW`, `MEDIUM`, `HIGH`), optional due date, and optional assignment data in the backend API.
- Project task board with status columns, filters, sorting, and paginated task results.
- Drag-and-drop status changes, with a status selector as an alternative.
- Project summary counts for each status and overdue tasks.
- Loading, empty, and error states, plus delete confirmation.
- Owner-only project and task access enforced by the backend.
- Development-only demo account and sample data.
- Docker Compose setup for the frontend, backend, and persistent H2 database.

The current frontend intentionally omits assignee controls. Assignment fields remain supported by the backend; when editing an existing task through the UI, its existing assignment is retained.

## Technology

- **Frontend:** React 18, TypeScript, Vite, React Router, Axios, Jest, and React Testing Library.
- **Backend:** Kotlin, Java 21, Spring Boot, Spring Security, Spring Data JPA, Bean Validation, and JJWT.
- **Database:** H2 (file-backed in the Docker Compose setup; in-memory by default for a native run).
- **Containers:** Docker multi-stage build, Nginx frontend server/reverse proxy, and Docker Compose.

## Run with Docker Compose (recommended)

Requirements: Docker Desktop (or Docker Engine) with Docker Compose v2.

From the repository root:

```sh
docker compose up --build
```

On the first run, Docker builds both images and downloads dependencies. Then open:

- **Web app:** <http://localhost:3000>
- **Backend API base:** <http://localhost:8080/api>

The frontend's Nginx server serves the web app and proxies `/api` requests to the backend. The backend uses the `dev` Spring profile and stores H2 data in the named `taskflow-data` Docker volume.

Useful commands:

```sh
# Start in the background
docker compose up --build -d

# Show service state
docker compose ps

# Follow logs
docker compose logs -f

# Stop services (keeps the database volume)
docker compose down

# Stop services and delete the database volume/data
docker compose down -v
```

The default host ports are `3000` (frontend) and `8080` (backend). If either is already occupied, stop the other service using that port or change the corresponding host-side port mapping in `docker-compose.yml`.

## Run locally without Docker

Requirements:

- Java 21
- Maven 3.9 or later
- Node.js 22 or later and npm

The backend requires a Base64-encoded JWT signing key. Generate a private development key before starting it.

### PowerShell

From the repository root, set the environment and start the backend:

```powershell
$bytes = New-Object byte[] 32
[Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($bytes)
$env:JWT_SECRET = [Convert]::ToBase64String($bytes)
$env:SPRING_PROFILES_ACTIVE = "dev"
cd backend
mvn spring-boot:run
```

In a second terminal, start the frontend:

```powershell
cd frontend
npm ci
npm run dev
```

### macOS/Linux

Terminal 1 — backend:

```sh
export JWT_SECRET="$(openssl rand -base64 32 | tr -d '\n')"
export SPRING_PROFILES_ACTIVE=dev
cd backend
mvn spring-boot:run
```

Terminal 2 — frontend:

```sh
cd frontend
npm ci
npm run dev
```

Vite prints the local development URL (normally <http://localhost:5173>). The frontend uses `http://localhost:8080/api` by default. To point it at a different API, copy `frontend/.env.example` to `frontend/.env` and set `VITE_API_BASE_URL`.

For local runs, H2 is in-memory by default, so its data is lost when the backend process stops. The development seeder runs only when the `dev` profile is enabled.

## Demo account and seed data

When the backend runs with `SPRING_PROFILES_ACTIVE=dev` (as Compose does), it creates this sample account and a sample project with tasks:

- **Email:** `demo@taskflow.local`
- **Password:** `TaskFlowDemo!23`

The seeder is idempotent for the demo account: restarting the app does not recreate the account if it already exists. In Docker, the sample data is stored in the persistent H2 volume. Remove the volume with `docker compose down -v` to reset the Docker database and seed again on next startup.

This account is for local evaluation only. Do not use the sample password for a deployed or shared production service.

## Using the app

1. Start the app with Docker Compose or the native steps above.
2. Sign in with the demo credentials, or register a new account.
3. Create a project from the projects page.
4. Open a project to see its task board and summary.
5. Create tasks with a title, optional description and due date, a status, and a priority.
6. Update status using drag-and-drop or the status selector; edit or delete a task from its card.
7. Use the board's filters, sort options, and pagination to find tasks.

Each registered user sees only their own projects and tasks through the API.

## REST API

Base URL: `http://localhost:8080/api` (Docker and native backend default).

Authentication endpoints are public. All project and task endpoints require:

```http
Authorization: Bearer <token>
```

Register and login return a JSON object containing `token` and `user` (`name`, `email`). Send the returned token as the bearer token on subsequent protected requests.

### Authentication

| Method | Endpoint | Description | Auth |
|---|---|---|---|
| `POST` | `/auth/register` | Create an account | No |
| `POST` | `/auth/login` | Sign in and receive a JWT | No |

Example registration request:

```json
{
  "name": "Alex Example",
  "email": "alex@example.com",
  "password": "ChangeMe123!"
}
```

Example login request:

```json
{
  "email": "demo@taskflow.local",
  "password": "TaskFlowDemo!23"
}
```

Example using curl (run after Compose is up):

```sh
curl -X POST http://localhost:8080/api/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"email":"demo@taskflow.local","password":"TaskFlowDemo!23"}'
```

### Projects and project tasks

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/projects` | List the signed-in user's projects |
| `POST` | `/projects` | Create a project |
| `GET` | `/projects/{projectId}/tasks` | List project tasks (paged; supports filters and sorting) |
| `POST` | `/projects/{projectId}/tasks` | Create a task in the project |
| `GET` | `/projects/{projectId}/summary` | Get task status and overdue counts |

Create project request:

```json
{
  "name": "Website refresh",
  "description": "Plan and deliver the new site"
}
```

Create task request:

```json
{
  "title": "Prepare page designs",
  "description": "Draft the first set of page layouts",
  "status": "TODO",
  "priority": "HIGH",
  "dueDate": "2030-06-30",
  "assigneeId": null
}
```

`dueDate` uses `YYYY-MM-DD`; it can be `null` or omitted. `status` values are `TODO`, `IN_PROGRESS`, and `DONE`. `priority` values are `LOW`, `MEDIUM`, and `HIGH`. Project names are limited to 80 characters; task titles to 120 characters. Descriptions are optional (project: up to 500 characters; task: up to 2,000 characters).

Task listing query parameters:

| Parameter | Allowed values / default | Meaning |
|---|---|---|
| `status` | `TODO`, `IN_PROGRESS`, `DONE` (optional) | Filter by status |
| `priority` | `LOW`, `MEDIUM`, `HIGH` (optional) | Filter by priority |
| `assigneeId` | UUID (optional) | Filter by assignee |
| `sort` | `dueDate` (default), `priority` | Sort order |
| `page` | `0` (default) | Zero-based page index |
| `size` | `20` (default), maximum `100` | Page size |

Example:

```text
GET /api/projects/{projectId}/tasks?status=IN_PROGRESS&priority=HIGH&sort=dueDate&page=0&size=20
```

The task list uses Spring's paged response format, including `content`, `totalElements`, and `totalPages`. The project summary returns counts named `todo`, `inProgress`, `done`, and `overdue`.

### Task operations

| Method | Endpoint | Description |
|---|---|---|
| `PUT` | `/tasks/{taskId}` | Update task fields |
| `PATCH` | `/tasks/{taskId}/status` | Change only the task status |
| `DELETE` | `/tasks/{taskId}` | Delete a task (returns `204 No Content`) |

Status update request:

```json
{
  "status": "IN_PROGRESS"
}
```

The backend validates request fields and enforces ownership for project and task reads and writes. Requests for resources the current user does not own are not exposed as accessible resources.

## Tests

Backend tests (service-level and HTTP integration tests):

```sh
cd backend
mvn test
```

Frontend component/page tests:

```sh
cd frontend
npm ci
npm test
```

Frontend type-check and production build:

```sh
cd frontend
npm run build
```

The Docker backend image build runs the Maven package lifecycle, including backend tests, before creating the runtime image.

## Configuration and security

- `JWT_SECRET` is required by the backend and must be Base64-encoded. The signing implementation decodes it as Base64 and expects enough key material for HMAC-SHA signing.
- `docker-compose.yml` currently includes a **shared development/demo key as a convenience default**. It is public in source control by design and must never be treated as a production secret. Anyone with that key can potentially sign tokens accepted by an instance configured with it.
- For a private local Compose secret, set `JWT_SECRET` in your shell or create a root `.env` file (ignored by Git); Compose uses the environment variable when provided. Example generation on macOS/Linux: `openssl rand -base64 32`.
- For production, supply a strong unique secret through your deployment's secret manager/environment, do not use the repository's shared default or demo account, and use HTTPS.
- Use the same secret across backend instances that need to validate the same JWTs. Changing the key invalidates previously issued tokens.
- The Docker entrypoint generates a random key only if `JWT_SECRET` is empty or not set in the container environment. With the Compose default configured, this fallback is not normally used by the included Compose file.
- The Docker image does not copy the root `.env` into its build context; `.env` and `.env.*` are excluded by `.dockerignore` (except `.env.example`).

## Project layout

```text
.
├── backend/
│   ├── src/main/kotlin/com/taskflow/  # API, security, services, entities, repositories
│   ├── src/test/kotlin/               # Service and integration tests
│   └── pom.xml
├── frontend/
│   ├── src/api.ts                     # Axios client and API helpers
│   ├── src/AuthContext.tsx            # Authentication state
│   ├── src/components/                # Reusable UI components
│   ├── src/pages/                     # Authentication, projects, and task board
│   └── package.json
├── docker/
│   ├── entrypoint.sh                  # JWT key fallback and backend startup
│   └── nginx.conf                     # Static frontend and /api reverse proxy
├── Dockerfile                         # Multi-stage frontend/backend images
└── docker-compose.yml                 # Services, ports, environment, and database volume
```

## Troubleshooting

- **Port 3000 or 8080 is busy:** Stop the process using that port or change the host side of the matching mapping in `docker-compose.yml` (for example, `3001:80`).
- **Docker build fails:** Confirm Docker Desktop's engine is running, then retry `docker compose up --build`.
- **Login fails after changing the JWT key:** Log in again; tokens issued with the previous key are no longer valid.
- **Demo account/data is missing:** Check that the backend has `SPRING_PROFILES_ACTIVE=dev`. The included Compose file sets this profile automatically.
- **Docker data needs a full reset:** `docker compose down -v` removes the database volume and all persisted application data; the development seed data is recreated on next start.
- **Frontend cannot reach the API in a native run:** Ensure the backend is running at port `8080`, or set `VITE_API_BASE_URL` in `frontend/.env` to the correct `/api` base URL.
