# TriageIQ: Problem Statement

## Who has the problem?
Software teams that run automated tests in CI/CD pipelines (Jenkins, GitHub Actions).

## What is the problem?
When a pipeline fails, engineers manually read long logs to find out why. Many failures
share the same root cause, and some tests fail randomly (flaky tests).

## Why does it hurt?
- Hours of repeated manual investigation.
- Flaky tests reduce trust in the test suite.
- Knowledge of past fixes is lost when people leave.

## How will we know it is solved? (success measures)
- A failure report can be uploaded and viewed in one place.
- Similar failures are grouped automatically.
- Flaky tests are flagged.
- The system suggests a likely cause from past failures.