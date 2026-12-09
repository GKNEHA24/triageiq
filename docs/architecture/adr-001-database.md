# ADR-001: Use PostgreSQL as the main database

## Status
Accepted

## Context
TriageIQ stores test reports and failures. Data has clear relationships
(a report has many failures), and we need to search and filter it.

## Decision
Use PostgreSQL.

## Why
- Handles relationships between tables well
- Free and open source
- Runs in a Docker container on a laptop
- Widely used in companies

## Alternatives considered
- MongoDB: flexible, but our data is structured
- A plain file: no searching, no safe updates

## My own reason
data base is more ordered and vast
