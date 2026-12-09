# TriageIQ: MVP Scope and Release Plan

## MVP definition (v0.1: walking skeleton)
One user uploads a JUnit XML test report. The system validates it, stores each
failure in a database, and lets the user list the failures.

### In scope for v0.1
- FR-01, FR-02, FR-03, FR-04 (upload, validate, store, list)
- Basic automated tests for the upload and list behaviour
- Runs locally

### Deliberately NOT in v0.1
- Login and roles
- Pretty dashboard (a simple API response is enough)
- Failure grouping, flaky detection, AI suggestions, alerts
- Kafka, Redis, Kubernetes, cloud

## Release plan
| Release | Goal | Stories |
|---------|------|---------|
| v0.1 | Walking skeleton | US-01, US-02 (basic) |
| v0.2 | Usable product | US-02 (dashboard), login, tests, Docker |
| v0.3 | Smart and scalable | US-03, flaky detection, caching, events |
| v1.0 | Production-style | AI root-cause suggestions, alerts, observability, deployment |

## Definition of Done (applies to every feature)
- Code works and is committed with a clear message
- Automated tests pass
- Documentation updated
- I can explain how it works without looking at the code

## Risks
- Low RAM (about 6 GB): run only the services needed for the current step.
- Scope creep: new ideas go into a backlog, not into the current release.