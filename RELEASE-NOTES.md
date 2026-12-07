# Release Notes — Equipment Reservation Service 1.0.0

## What this release does

Local Java service (JDK 17+, Maven) for reserving finite equipment stock over
inclusive integer day ranges through a plain CLI, backed by embedded H2.

Fixed inventory (seeded on startup, resettable):
- P1 Projector — 2 units
- T1 Tripod — 3 units
- M1 Microphone — 1 unit

## Features

- **Reserve** (UC-01): validates item, quantity (> 0), date range (start <= end),
  then per-day capacity over the inclusive range; rejects on the first conflicting
  day, naming it. Persisted ACTIVE in one transaction.
- **Cancel** (UC-02): marks CANCELLED, keeps the record, releases stock. Idempotent
  — a repeat returns ALREADY_CANCELLED without releasing stock again.
- **Availability** (UC-03): available units per day, ACTIVE reservations only.
- **Reset**: removes all reservations and re-seeds inventory for reproducible demos.
- **Persistence**: file-based H2; data survives restart (single process).

## Rules (centralised, never duplicated)

One domain location — `com.abhay.reservation.service.CapacityPolicy` — implements
both rules used by every entry point:

- Overlap predicate: `newStart <= existingEnd && newEnd >= existingStart`
- Capacity invariant: for every requested day, active demand + requested quantity
  <= stock; first conflicting day reported

The CLI and the JDBC repository contain no copy of these rules (ADR-004).

## Reliability

- Validation runs before anything is persisted; invalid objects cannot enter storage.
- Validation + insertion run in a single JDBC transaction per operation.
- Failures roll back; persistence failures are reported as failures, never success.
- User-facing errors are readable messages; no stack traces are leaked to the CLI.
- Exceptions are not swallowed: each layer either handles, rolls back, or rethrows.

## Concurrency limits (documented)

The application is single-process (ADR-006). Multiple JVMs or instances sharing
the H2 file are not coordinated — distributed locking is out of scope. If
multi-instance deployment is needed, add a coordination layer (e.g. advisory lock
or database-level serialization) before going live.

## Test results

18 tests, 18 passed, 0 failures (JUnit 5, Surefire). Covers: touching date
boundaries (accepted/rejected), duplicate cancel, unknown item, unknown
reservation, zero/negative quantity, reversed range, quantity-based capacity,
cancel releases stock, availability ignores cancelled records, persistence across
restart.

## Files

- Source: `src/main/java/com/abhay/reservation/...`
- Tests: `src/test/java/com/abhay/reservation/...`
- CLI: `com.abhay.reservation.Main` (entry point), `com.abhay.reservation.cli.ReservationCli`
- Evidence: `evidence/test-results.md`, `evidence/surefire/`, `evidence/demo/demo-transcript.txt`
- Starter-kit records: `resources/starter-kit/evidence-log.csv`,
  `resources/starter-kit/file-index.csv`, worksheets 01–06

## Build and run

```bash
mvn clean test
mvn -q dependency:build-classpath -Dmdep.outputFile=target/cp.txt
java -cp "target/classes:$(cat target/cp.txt)" com.abhay.reservation.Main <command>
```

See README.md for the full command reference and the required boundary example.
