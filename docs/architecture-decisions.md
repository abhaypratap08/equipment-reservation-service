# Architecture decisions

## ADR-001: Keep the first implementation framework-light

**Decision:** Use plain Java with Maven, JDBC and embedded H2. Keep the domain and reservation rules independent of database and interface code.

**Reason:** The official brief explicitly permits plain Java with embedded H2 or SQLite and does not require public hosting or an application server. A local CLI is sufficient and keeps the core rules inspectable.

## ADR-002: Preserve cancellation history

**Decision:** Mark reservations `CANCELLED`; do not delete records. All stock calculations must filter to `ACTIVE` reservations only.

**Reason:** This retains an audit trail and ensures cancellation releases stock without erasing history.

## ADR-003: Use inclusive integer day ranges

**Decision:** Represent `start_day` and `end_day` as integers and include both endpoints.

**Reason:** This matches the brief and avoids introducing calendar/time-zone complexity not requested by the project.

## ADR-004: Centralize overlap and capacity validation

**Decision:** Put the overlap predicate in one named method and per-day capacity enforcement in one domain/service policy. Do not duplicate it in CLI or repository code.

**Reason:** All entry points must enforce identical rules. The predicate is `newStart <= existingEnd && newEnd >= existingStart`.

## ADR-005: Define duplicate cancellation explicitly

**Decision:** A second cancellation returns `RESERVATION_ALREADY_CANCELLED`; it does not mutate state again.

**Reason:** The detailed cancel use case defines an already-cancelled failure. This is an explicit domain outcome rather than silent repeated success. Revisit only if the mentor directs idempotent success.

## ADR-006: Keep initial deployment single-process

**Decision:** The first version is a local single-process application using H2. Reservation validation and insertion must be executed atomically in one transaction.

**Reason:** This satisfies the local project scope. Multiple JVMs or distributed deployments would need stronger coordination/locking and are outside the initial deliverable.
