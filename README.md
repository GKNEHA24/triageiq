# TriageIQ

AI-powered CI/CD failure and incident triage platform. Work in progress.

See `docs/` for the problem statement, user stories, requirements and MVP scope.

## Planned tech stack
Spring Boot, FastAPI, PostgreSQL, React, Docker, Kubernetes.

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
