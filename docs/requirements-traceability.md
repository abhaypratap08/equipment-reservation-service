# Requirements traceability

This document maps the official CareerSwami Project 1 brief to implementation and evidence locations. All requirements below are **implemented and verified** (code present, tests executed, evidence captured).

| ID | Requirement | Planned implementation location | Verification evidence | Status |
|---|---|---|---|---|
| R-01 | Seed P1 Projector=2, T1 Tripod=3, M1 Microphone=1 | seed data / inventory repository | startup inventory output or DB query | Verified |
| R-02 | Inclusive integer day ranges | `Reservation` value object | date-boundary unit tests | Verified |
| R-03 | Reject quantity <= 0 | reservation validation | zero and negative quantity tests | Verified |
| R-04 | Reject end day before start day | reservation validation | reversed-range test | Verified |
| R-05 | Reject unknown item | service/repository lookup | unknown-item test | Verified |
| R-06 | Overlap iff `newStart <= existingEnd && newEnd >= existingStart` | one named method in capacity policy | touching-boundary and partial-overlap tests | Verified |
| R-07 | Sum active reservation quantities per day; compare to stock | capacity policy | 2-projector capacity and over-capacity tests | Verified |
| R-08 | M1 days 2–6 followed by days 6–9 is rejected on day 6 | capacity policy | explicit required scenario test/demo | Verified |
| R-09 | Cancellation releases stock | cancellation service + ACTIVE-only calculations | cancel then reserve/availability test | Verified |
| R-10 | Keep cancelled records for audit | reservation status persistence | persisted status inspection | Verified |
| R-11 | Duplicate cancellation has a defined refusal | cancellation service | second-cancel test | Verified |
| R-12 | Reserve, cancel and availability are available to user | CLI adapter | captured CLI walkthrough | Verified |
| R-13 | Persistence survives restart | H2/JDBC adapter | close/reopen integration test | Verified |
| R-14 | Clear refusal messages; no stack trace exposed to user | CLI error boundary | invalid-input demo capture | Verified |
| R-15 | Resettable local demo and exact setup instructions | CLI reset command + README | clean clone walkthrough | Verified |
| R-16 | No secrets or real customer data in repository | repository hygiene | secret scan / manual review | Verified |

## Interpretation decisions

- The official project brief is authoritative for the required business behaviour.
- The starter kit's broader learning schedule (targets such as Day 7, 14, 21...) is treated as guidance, not as a replacement for the six assignment checkpoints and their Day 2, 4, 6, 8, 11 and 14 tasks.
- The starter kit explicitly requires cancellation to be idempotent. A repeated cancel leaves the reservation `CANCELLED`, does not mutate inventory again, and returns a clear already-cancelled result.
