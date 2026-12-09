# TriageIQ: Requirements

## Functional requirements (what it does)
- FR-01: The system shall accept test reports in JUnit XML format. (US-01)
- FR-02: The system shall reject empty or malformed files with a clear error. (US-01)
- FR-03: The system shall store each failure with its project, test name,
  error message and timestamp. (US-02)
- FR-04: The system shall list failures and allow filtering by project and date. (US-02)
- FR-05: The system shall group failures with similar error messages. (US-03)

## Non-functional requirements (how well it does it)
- NFR-01 Performance: A 1 MB report shall be processed in under 5 seconds.
- NFR-02 Performance: 95% of dashboard page loads shall finish in under 2 seconds.
- NFR-03 Security: Only logged-in users can view or upload failures.
- NFR-04 Reliability: A crash in one component shall not lose already-stored data.
- NFR-05 Maintainability: Every service shall have automated tests and a README.
- NFR-06 Resource limit: The MVP shall run on a laptop with ~6 GB usable RAM.

## Out of scope for the first version
- Running the tests (TriageIQ only reads results).
- Automatically fixing bugs.