# TriageIQ

AI-powered CI/CD failure and incident triage platform. Work in progress.

See `docs/` for the problem statement, user stories, requirements and MVP scope.

## Planned tech stack
Spring Boot, FastAPI, PostgreSQL, React, Docker, Kubernetes.

## Run locally (v0.1)

Requirements: Docker.

```bash
cp .env.example .env        # then set DB_PASSWORD in .env
docker compose up -d --build
curl -F "project=demo" -F "file=@samples/sample.xml" http://localhost:8080/api/v1/reports/upload
curl http://localhost:8080/api/v1/failures
docker compose down
```

The API takes about 40 seconds to start on a small laptop. Check it with
`curl http://localhost:8080/actuator/health`.
