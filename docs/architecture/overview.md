# TriageIQ: Architecture Overview (v0.1)

User --> Dashboard (React) --> API (Spring Boot) --> Database (PostgreSQL)

- Dashboard: shows the list of failures
- API: accepts uploaded test reports and returns failures
- Database: stores reports and failures

Later versions add: login, caching, events, AI service.