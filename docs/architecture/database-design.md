# TriageIQ: Database Design (v0.1)

## Table: reports
| Column | Meaning |
|--------|---------|
| id | primary key |
| project | project name |
| file_name | uploaded file name |
| uploaded_at | upload time |

## Table: failures
| Column | Meaning |
|--------|---------|
| id | primary key |
| report_id | foreign key to reports.id |
| test_name | failed test name |
| error_message | why it failed |

Relationship: one report has many failures.

