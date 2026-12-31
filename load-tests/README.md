# Load tests

A Locust load test for the API. Locust, the API, PostgreSQL, Prometheus and Grafana all ran on one
4-core laptop, so use these numbers to compare changes, not as capacity claims.

## Run

```bash
python3 -m venv load-tests/.venv && source load-tests/.venv/bin/activate
pip install -r load-tests/requirements.txt
docker compose --profile monitoring up -d --no-build
read -s -p "Admin password: " TRIAGEIQ_PASSWORD; echo; export TRIAGEIQ_PASSWORD
cd load-tests
python seed.py 100
locust -f locustfile.py --headless -u 20 -r 5 -t 90s --host http://localhost:8080 --csv results/baseline
```

Watch the "TriageIQ API" dashboard in Grafana (http://localhost:3001) while it runs.

## Baseline: 100 seeded reports, 20 users, 90 seconds

| Request | Requests | Failures | Avg (ms) | p95 (ms) |
|---|---|---|---|---|
| GET /failure-groups | 457 | 0 | 22.3 | 40 |
| GET /failures | 472 | 0 | 41.3 | 78 |
| GET /flaky-tests | 279 | 0 | 31.0 | 56 |
| POST /auth/login | 20 | 0 | 271.0 | 400 |
| POST /reports/upload | 179 | 0 | 78.5 | 120 |
| Aggregated | 1407 | 0 | 41.1 | 95 |

Login is slow on purpose (BCrypt password hashing). GET /failures returns every row, so its cost
grows with the data.
