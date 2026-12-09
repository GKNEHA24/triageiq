# TriageIQ: User Stories

## Priority legend
Must = needed for the first working version. Should = important, soon after.
Could = nice to have. Won't = not now.

## US-01 (Must): Upload a failure report
As a QA engineer, I want to upload a test report from my pipeline,
so that all my failures are stored in one place.

Acceptance criteria:
- Given a valid PyTest or Robot Framework report, when I upload it, then it is accepted.
- Given a broken or empty file, when I upload it, then I see a clear error message.

## US-02 (Must): View failures on a dashboard
As a developer, I want to see a list of recent failures,
so that I can quickly find what broke.

Acceptance criteria:
- Given reports were uploaded, when I open the dashboard, then I see the failures listed.
- I can filter by project and date.

## US-03 (Should): See similar failures grouped
As a QA engineer, I want similar failures grouped together,
so that I investigate each root cause only once.

Acceptance criteria:
- Given 10 failures with the same error message, when grouped, then they appear as one group.


