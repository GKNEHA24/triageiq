# TriageIQ

AI-powered CI/CD failure and incident triage platform. Work in progress.

See `docs/` for the problem statement, user stories, requirements and MVP scope.

## Features

- Upload JUnit XML test reports through the API; failed tests are extracted and stored in PostgreSQL
- JWT login (single admin account for now)
- Failures with the same cause are grouped using an error fingerprint that ignores numbers, ids and hex values
- React + TypeScript dashboard with a groups table and a failures table
- Database schema managed with Flyway migrations
- Every test result is stored, so tests that pass in some runs and fail in others are flagged as flaky, with their failure rate
- Docker Compose runs the database, API and web app; GitHub Actions runs all tests on every pull request

## API

| Method | Path | What it does |
|--------|------|--------------|
| POST | /api/v1/auth/login | Log in and get a token |
| POST | /api/v1/reports/upload | Upload a JUnit XML report (multipart: project, file) |
| GET | /api/v1/reports | List reports |
| GET | /api/v1/failures | List failures (optional ?project=) |
| GET | /api/v1/failures/{id} | Show one failure |
| GET | /api/v1/failure-groups | List failure groups with counts (optional ?project=) |
| GET | /api/v1/flaky-tests | List flaky tests with runs and failure rate (optional ?project=) |
| GET | /api/v1/health | Health check (no login needed) |

All endpoints except login and health need the header Authorization: Bearer TOKEN.

## Testing

```bash
cd api && ./mvnw test
```

Docker must be running: the integration tests start a real PostgreSQL with Testcontainers and run the Flyway migrations.

## Tech stack

**Built:** Java 21, Spring Boot, Spring Security (JWT), Spring Data JPA, PostgreSQL, Flyway, React, TypeScript, JUnit 5, Testcontainers, Docker Compose, GitHub Actions

**Planned:** FastAPI service for AI features, Kubernetes

## Run locally

Requirements: Docker.

```bash
cp .env.example .env     # then edit .env: set DB_PASSWORD and AUTH_PASSWORD,
                         # and a JWT_SECRET (e.g. the output of: openssl rand -hex 32)
docker compose up -d --build
```

The API takes about 40 seconds to start. Then open http://localhost:3000 and log in
as `admin` with your `AUTH_PASSWORD`. The dashboard lists the stored test failures.

To upload a JUnit XML report through the API:

```bash
TOKEN=$(curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"YOUR_AUTH_PASSWORD"}' \
  | python3 -c 'import sys,json; print(json.load(sys.stdin)["accessToken"])')

curl -H "Authorization: Bearer $TOKEN" -F "project=demo" -F "file=@samples/sample.xml" \
  http://localhost:8080/api/v1/reports/upload

docker compose down
```

Authentication is a single admin account for now. A users table is planned.
