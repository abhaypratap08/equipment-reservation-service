# Equipment Reservation Service

A local Java application for reserving a finite inventory of equipment over **inclusive integer day ranges**. The primary invariant is that active reservations must never consume more units on any day than the item's stock.

## Project status

This repository currently contains the requirements baseline and Day 1 design deliverables. Implementation and test results will be added only after they are built and verified.

- [x] Day 1: requirements, domain model, use cases, architecture baseline and starter-kit integration
- [ ] Day 2: domain models, validation and repository abstraction
- [ ] Day 3: reserve, cancel, availability and persistence
- [ ] Day 4: automated boundary and restart tests
- [ ] Day 5: reliability, exception handling, logging and transaction review
- [ ] Day 6: reproducible handover, examples and final evidence

## Requirements

- JDK 17 or later
- Apache Maven (record the exact output of `mvn --version` in your evidence)
- Maven Wrapper will be added if needed for a reproducible build environment

The project targets Java 17 bytecode for portability. A newer JDK can compile and run it.

## Build and test

```bash
mvn clean test
```

## Run

The runnable CLI will be delivered with the reservation workflow implementation. Until then, this repository is a design baseline, not a finished application.

## Fixed inventory

| Item ID | Equipment | Total stock |
|---|---|---:|
| P1 | Projector | 2 |
| T1 | Tripod | 3 |
| M1 | Microphone | 1 |

The original inventory file is preserved at `resources/starter-kit/items.csv`.

## Business rules

1. Both `startDay` and `endDay` are inclusive.
2. Two ranges overlap exactly when `newStart <= existingEnd && newEnd >= existingStart`.
3. For every day in the requested range, sum quantities of active reservations for that item. Reject if existing demand plus requested quantity exceeds total stock.
4. Quantity must be a positive integer.
5. Reject `endDay < startDay`.
6. Reject unknown item IDs.
7. Cancellation changes status to `CANCELLED`; it does not delete the reservation. Only `ACTIVE` reservations consume stock.
8. Cancellation is idempotent: repeating a cancellation leaves the record `CANCELLED` and does not release stock a second time.
9. Persistence failures must not be reported as successful operations. User-facing errors must be readable, not raw stack traces.

### Required boundary example

An active one-unit reservation for microphone `M1` on days 2–6 must cause a second one-unit request for days 6–9 to be rejected on day 6. The ranges overlap because both include day 6.

### Capacity example

Two one-unit reservations for projector `P1` over the same dates are valid because stock is two. A third overlapping unit is not valid. Capacity is based on summed quantity per day, not reservation count.

## Architecture

The intended dependency direction is:

`CLI / input adapter -> ReservationService -> domain rules -> repository interface -> H2/JDBC adapter`

The overlap predicate and per-day capacity validation belong in one domain/service location. The CLI and persistence adapter must not implement duplicate versions of the rule. The initial application is single-process; multi-instance distributed locking is out of scope and will be documented as a limitation.

## Documentation

- [Domain model](docs/domain-model.md)
- [Use cases](docs/use-cases.md)
- [Architecture decisions](docs/architecture-decisions.md)
- [Requirements traceability](docs/requirements-traceability.md)
- [Day-wise delivery plan](docs/daywise-plan.md)
- [Evidence and starter-kit guide](resources/starter-kit/README.md)

## Evidence policy

The supplied evidence log and worksheet templates are preserved under `resources/starter-kit/`. A blank or not-run test is not a pass. Record actual commands, actual output, and evidence filenames. Do not invent test results, users, interviews or measured improvements.

## AI assistance and attribution

AI assistance was used for planning, documentation review and scaffolding. The student must inspect, understand, run and validate all implementation code before claiming it as completed work. Record the specific assistance and the checks personally performed in the final reflection. Credit any external material reused.
