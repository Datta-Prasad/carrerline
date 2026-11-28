# CareerLink Talent Acquisition System

CareerLink is a Spring Boot microservices application for managing job listings,
user accounts, candidate profiles, and job applications. Eureka provides service
discovery, and the API Gateway routes requests to the services.

## Services

| Service | Port | Responsibility |
| --- | ---: | --- |
| EurekaServer | 8761 | Service registry and Eureka dashboard |
| APIGATEWAY | 2000 | Routes `/jobs/**`, `/company/**`, `/categories/**`, `/profile/**`, and `/application/**` |
| JobService | 2001 | User registration and login, JWT issuance, jobs, companies, and categories |
| ProfileService | 2002 | Candidate and recruiter profiles |
| ApplicationService | 2003 | Job application management |

Each service has its own PostgreSQL configuration in its `src/main/resources/application.properties`.
Eureka-backed service calls require EurekaServer and the target service to be running.

## Requirements

- JDK 17 for APIGATEWAY, ApplicationService, EurekaServer, and ProfileService
- JDK 21 for JobService
- Docker Engine with Docker Compose v2 for the containerized setup
- PostgreSQL for running services directly on the host

Each service includes a Maven wrapper, so a separate Maven installation is not
required.

## Run with Docker Compose

Copy `.env.example` to `.env` and replace the sample PostgreSQL password and
JWT secret with values for your local environment. The JWT secret must be at
least 32 bytes.

```powershell
Copy-Item .env.example .env
docker compose up --build
```

Compose builds the five application images locally and pulls the official
`postgres:17-alpine` image from Docker Hub. PostgreSQL data is persisted in the
`postgres-data` Docker volume. Services are available through the API Gateway
at `http://localhost:2000`; the database is exposed on the port configured by
`POSTGRES_PORT` (55432 in the supplied example).
Run `docker compose down` to stop the stack without deleting database data.
Avoid `docker compose down -v` unless you intend to delete that data.

The database URL, username, and password are configurable through
`SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, and
`SPRING_DATASOURCE_PASSWORD` when running a service directly on the host.

## Run locally

When running the services directly on Windows, set
`SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, and
`SPRING_DATASOURCE_PASSWORD` in the shell to point to a PostgreSQL instance.
Set `JWT_SECRET` to a persistent secret of at least 32 bytes if JobService
tokens should remain valid across restarts. `start-all.bat` inherits these
environment variables from the shell.

From the repository root in Windows:

```powershell
.\start-all.bat
```

The script starts EurekaServer first, then the services and API Gateway in
separate terminal windows. It checks for a responding Eureka instance before
starting the other services. Startup is asynchronous; confirm each service is
ready in its terminal before calling its API.

To stop processes listening on the configured service ports:

```powershell
.\stop-all.bat
```

## Swagger UI

- [API Gateway](http://localhost:2000/swagger-ui/index.html)
- [JobService](http://localhost:2001/swagger-ui/index.html)
- [ProfileService](http://localhost:2002/swagger-ui/index.html)
- [ApplicationService](http://localhost:2003/swagger-ui/index.html)

The Swagger UI for each service can also be opened directly using its port.

## Authentication

JobService handles registration, login, password hashing, and JWT creation.
Public registration supports `JOB_SEEKER` and `RECRUITER`; administrator
accounts cannot be created through public registration. To bootstrap the first
administrator with Docker Compose, set both `ADMIN_USERNAME` and
`ADMIN_PASSWORD` in `.env`. JobService creates that account once and stores its
password as a BCrypt hash; if that username already belongs to a non-admin
account, startup fails instead of granting it administrator privileges. Leave
both settings empty when no bootstrap account is needed. After setting them,
rebuild and restart JobService with
`docker compose up -d --build --force-recreate job-service`.

Log in at `POST /jobs/login` (or the compatibility alias
`POST /jobs/auth/login`) to obtain a JWT. In a service's Swagger UI, select
**Authorize** and provide the bearer token when calling protected JobService
operations. An authenticated administrator can create additional administrators
with `POST /jobs/admins` using a JSON body containing `username` and `password`.
This endpoint requires an administrator bearer token; it is not available to
public registration or other user roles.

Set a private `JWT_SECRET` of at least 32 UTF-8 bytes for tokens that remain
valid across restarts. If it is not set, JobService uses a temporary key, which
invalidates tokens when the service restarts. Changing `JWT_SECRET` also
invalidates previously issued tokens; log in again to get a token signed with
the current key. See [AUTHENTICATION.md](AUTHENTICATION.md) for local setup
instructions and security limitations.

## API examples

Create a job application through ApplicationService:

```http
POST http://localhost:2003/application/add
Content-Type: application/json
```

```json
{
  "jobId": 3,
  "userId": 4,
  "status": "APPLIED"
}
```

The referenced job and user profile must already exist. ApplicationService
validates them by calling JobService and ProfileService.
