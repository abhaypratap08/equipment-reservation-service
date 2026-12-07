# Test Results — Equipment Reservation Service

**Command:** `mvn clean test`
**JDK:** Eclipse Adoptium Temurin 17.0.14
**Maven:** Apache Maven 3.9.9
**Test framework:** JUnit 5 (junit-jupiter 5.11.4), Maven Surefire 3.5.2
**Date:** 2026-12-07

## Summary

| Suite | Tests | Failures | Errors | Skipped |
|---|---:|---:|---:|---:|
| com.abhay.reservation.ReservationServiceTest | 15 | 0 | 0 | 0 |
| com.abhay.reservation.CapacityPolicyTest | 3 | 0 | 0 | 0 |
| **Total** | **18** | **0** | **0** | **0** |

Result: **BUILD SUCCESS**. A blank or not-run test is not a pass; all 18 tests were run and passed.

## Test inventory

ReservationServiceTest (15):

1. reserveValidReservationIsStoredAsActive — valid reservation stored ACTIVE
2. touchingBoundariesOverlapAndSecondRequestIsRejectedOnSharedDay — M1 days 2–6 then 6–9 rejected **on day 6** (required boundary scenario)
3. nonTouchingBoundariesDoNotOverlapAndAreBothAccepted — M1 days 2–5 then 6–9 accepted
4. zeroAndNegativeQuantitiesAreRejectedBeforeStorage — quantities 0 and -3 refused
5. reversedDateRangeIsRejectedBeforeStorage — endDay 2 < startDay 6 refused
6. unknownItemIsRejected — item ZZ refused with readable message
7. capacityIsQuantityBasedTwoProjectorsAcceptedThirdRejected — two P1 units accepted, third refused
8. overbookMidRangeIsRejectedNotJustFirstDay — capacity checked for every day, not just the first
9. invalidObjectsCannotSilentlyEnterStorage — invalid attempts leave no row behind
10. cancelReleasesStockAndRecordRemainsCancelled — cancel releases stock; record stays CANCELLED
11. duplicateCancelIsIdempotentAndDoesNotReleaseStockTwice — second cancel is ALREADY_CANCELLED; rebooking works
12. cancelUnknownReservationIsRejected — unknown reservation id refused
13. availabilityCountsOnlyActiveReservations — cancelled reservations ignored by availability
14. availabilityRejectsUnknownItemAndReversedRange
15. reservationSurvivesServiceRestart — file-based H2; data survives close/reopen

CapacityPolicyTest (3):

1. overlappingRangesAreDetected — touching day 6, partial, identical, containment
2. nonOverlappingRangesAreNotDetected — day 5 end / day 6 start does not overlap
3. capacityCheckReportsFirstConflictDay — first conflicting day reported

## Evidence

- `evidence/surefire/TEST-com.abhay.reservation.ReservationServiceTest.xml`
- `evidence/surefire/TEST-com.abhay.reservation.CapacityPolicyTest.xml`
- Full run output captured locally; exit code 0.

## Known defects / open items (as observed)

None. All acceptance criteria from worksheet-04.csv are covered: touching date boundaries, duplicate cancel, unknown item. No known defects at handover.

**Limitation (documented):** single-process only; no distributed locking across JVMs (ADR-006 in docs/architecture-decisions.md). Concurrency within one process is serialised by one transaction per operation, but multi-instance deployments are out of scope.
