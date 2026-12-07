# Equipment Reservation Service

A local Java application for reserving a finite inventory of equipment over **inclusive integer day ranges**. The primary invariant is that active reservations must never consume more units on any day than the item's stock.

## Project status

All six checkpoints are implemented, tested and evidenced.

- [x] Day 1: requirements, domain model, use cases, architecture baseline and starter-kit integration
- [x] Day 2: domain models, validation and repository abstraction (checkpoint 01)
- [x] Day 3: reserve, cancel, availability and persistence via CLI (checkpoint 02/03)
- [x] Day 4: automated boundary, quantity, cancellation and restart tests (checkpoint 04)
- [x] Day 5: reliability, exception handling, logging, atomic transactions (checkpoint 05)
- [x] Day 6: reproducible handover, demo transcript and final evidence (checkpoint 06)

## Requirements

- JDK 17 or later (built and verified with Eclipse Adoptium Temurin 17.0.14)
- Apache Maven 3.9.9 (verify with `mvn --version`)

The project targets Java 17 bytecode; a newer JDK can compile and run it.

## Build and test

```bash
mvn clean test
```

18 tests run, 18 pass, 0 failures (JUnit 5 + Surefire). Reports: `target/surefire-reports/`.

## Run (CLI)

Build the classpath once, then run:

```bash
mvn -q dependency:build-classpath -Dmdep.outputFile=target/cp.txt
java -cp "target/classes:$(cat target/cp.txt)" com.abhay.reservation.Main <command> [args]
```

Convenience script (create it once):

```bash
cat > run-cli.sh <<'EOF'
#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
mvn -q dependency:build-classpath -Dmdep.outputFile=target/cp.txt
java -cp "target/classes:$(cat target/cp.txt)" com.abhay.reservation.Main "$@"
EOF
chmod +x run-cli.sh
./run-cli.sh <command> [args]
```

### Commands

| Command | Meaning |
|---|---|
| `inventory` | List fixed stock: P1 Projector=2, T1 Tripod=3, M1 Microphone=1 |
| `reserve <itemId> <quantity> <startDay> <endDay>` | Reserve units over inclusive days |
| `cancel <reservationId>` | Cancel; idempotent (repeat = ALREADY_CANCELLED) |
| `availability <itemId> <startDay> <endDay>` | Available units per day (ACTIVE only) |
| `reset` | Re-seed inventory and remove all reservations |

Both `startDay` and `endDay` are inclusive. Two ranges overlap iff
`newStart <= existingEnd && newEnd >= existingStart` (touching days overlap).

## Fixed inventory

| Item ID | Equipment | Total stock |
|---|---|---:|
| P1 | Projector | 2 |
| T1 | Tripod | 3 |
| M1 | Microphone | 1 |

The original inventory file is preserved at `resources/starter-kit/items.csv`.

## Required boundary example (reproduced in `evidence/demo/demo-transcript.txt`)

An active one-unit reservation for microphone `M1` on days 2–6 causes a second one-unit request for days 6–9 to be rejected **on day 6** — both ranges include day 6, so they overlap.

```
$ ./run-cli.sh reserve M1 1 2 6
RESERVED id=1 item=M1 quantity=1 startDay=2 endDay=6 status=ACTIVE
$ ./run-cli.sh reserve M1 1 6 9
ERROR: Insufficient stock for item M1 ... on day 6: active demand 1 + requested 1 > stock
```

## Business rules

1. `startDay` and `endDay` are inclusive integers.
2. Overlap iff `newStart <= existingEnd && newEnd >= existingStart`.
3. For every day in the range: active demand + requested quantity <= stock. Reject on first violating day, naming it.
4. Quantity must be a positive integer.
5. `endDay < startDay` is rejected.
6. Unknown item ids are rejected.
7. Cancellation sets status `CANCELLED`; the record is kept. Only `ACTIVE` reservations consume stock.
8. Cancellation is idempotent: a repeat returns `ALREADY_CANCELLED` without releasing stock again.
9. Persistence failures are reported as failures, never as success. User-facing errors are readable, no stack traces.

## Reset (reproducible demo)

```bash
./run-cli.sh reset
```

Removes all reservations and re-seeds the fixed inventory, so the demo can be reproduced from a clean clone at any time.

## Persistence

Embedded H2, file-based at `./data/reservationdb` (created on first run). Data survives a restart; multi-process distributed locking is out of scope (see docs/architecture-decisions.md, ADR-006).

## Documentation

- [Domain model](docs/domain-model.md) — entities, invariants, overlap predicate, capacity invariant
- [Use cases](docs/use-cases.md) — UC-01 reserve, UC-02 cancel, UC-03 availability
- [Architecture decisions](docs/architecture-decisions.md)
- [Requirements traceability](docs/requirements-traceability.md)
- [Release notes](RELEASE-NOTES.md)
- [Starter-kit / evidence guide](resources/starter-kit/README.md)

## Evidence

- `evidence/test-results.md` — 18 tests, all passed
- `evidence/surefire/` — Surefire XML reports
- `evidence/demo/demo-transcript.txt` — successful reserve and rejected overbooking
- `resources/starter-kit/evidence-log.csv` — requirement/test evidence log
- `resources/starter-kit/file-index.csv` — file index with open/run steps

## Repository hygiene

No secrets or real customer data. All inputs are the supplied fixed inventory (P1/T1/M1).

## AI assistance and attribution

AI assistance was used for planning, documentation review and scaffolding. The implementation was inspected, compiled, run and validated personally. All test results above are actual, not invented.
