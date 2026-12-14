# TriageIQ

AI-powered CI/CD failure and incident triage platform. Work in progress.

See `docs/` for the problem statement, user stories, requirements and MVP scope.

## Planned tech stack
Spring Boot, FastAPI, PostgreSQL, React, Docker, Kubernetes.

## Run locally (v0.1)

Requirements: Java 21, Docker.

```bash
# 1. Start PostgreSQL and create the tables
docker run -d --name triageiq-db \
  -e POSTGRES_USER=triageiq -e POSTGRES_PASSWORD=devpassword -e POSTGRES_DB=triageiq \
  -p 127.0.0.1:5432:5432 -v triageiq-pgdata:/var/lib/postgresql/data postgres:17
docker exec -i triageiq-db psql -U triageiq -d triageiq < db/schema.sql

# 2. Start the API
cd api && ./mvnw spring-boot:run

# 3. Upload a JUnit XML report and list failures
curl -F "project=demo" -F "file=@report.xml" http://localhost:8080/api/v1/reports/upload
curl http://localhost:8080/api/v1/failures
```

The password above is for local practice only.
