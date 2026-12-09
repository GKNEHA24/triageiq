# ADR-002: Start with one service, add an AI service later

## Status
Accepted

## Context
TriageIQ needs an API now and an AI feature later. The development
laptop has limited memory (about 3 GB for Linux).

## Decision
- v0.1: one Spring Boot service
- Later: a separate FastAPI service for AI features

## Why
- Fewer parts to run and debug at the start
- AI work fits Python libraries better
- We split only when there is a real reason

## Alternatives considered
- Many microservices from day one: too heavy for this laptop and too complex for v0.1
- Everything in Python: Spring Boot is what many companies ask for

## My own reason
services that will be provide 