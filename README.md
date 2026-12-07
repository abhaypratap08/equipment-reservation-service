# Equipment Reservation Service

A local Java application for reserving a limited inventory of equipment over inclusive day ranges. The central invariant is that active reservations must never consume more units on any day than the item's stock.

## Project status

- [x] Assignment 01: requirements, domain model, use cases and setup plan
- [ ] Assignment 02: domain implementation and validation
- [ ] Assignment 03: reservation, cancellation, availability and persistence
- [ ] Assignment 04: automated boundary tests and evidence
- [ ] Assignment 05: reliability refactoring and release notes
- [ ] Assignment 06: reproducible handover and demo

## Requirements

- JDK 17 or later
- Apache Maven 3.9.9

The project targets Java 17 bytecode for portability. It can be built with newer JDKs, including JDK 21 and later.

## Build and test

```bash
mvn clean test
```

## Run

The executable application will be added in Assignment 03. Until then, this repository contains the verified requirements and design baseline.

## Inventory supplied by the brief

| Item ID | Equipment | Stock |
|---|---|---:|
| P1 | Projector | 2 |
| T1 | Tripod | 3 |
| M1 | Microphone | 1 |

## Core business rule

Day ranges are inclusive. Two ranges overlap exactly when `newStart <= existingEnd && newEnd >= existingStart`. For every day in the requested range, the sum of quantities in active overlapping reservations plus the requested quantity must be less than or equal to the item's stock.

The overlap predicate will be implemented once in a named domain/service method and reused wherever overlap is needed.

## Design decisions

- Cancellation changes reservation status to `CANCELLED`; it does not delete the record. This preserves an audit trail.
- Only `ACTIVE` reservations consume stock.
- Invalid requests are rejected before persistence.
- The first release is a local, single-process application. Multi-instance distributed locking is outside the brief and will be documented as a limitation.
- The project uses fictional inventory and reservation data only.

## Documentation

- [Domain model](docs/domain-model.md)
- [Use cases](docs/use-cases.md)
- [Architecture decisions](docs/architecture-decisions.md)

## Evidence policy

For every demonstrated case, record the expected result, actual result, captured test output or log, and conclusion. Do not claim a test passed until it has actually been run.

## AI assistance

AI assistance may be used for explanation, design review and debugging. All code and documentation must be reviewed, understood and validated by the student. Any reused material must be credited, in line with the internship brief.
