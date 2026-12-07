# Architecture decisions

## ADR-001: Keep the first implementation framework-light

**Decision:** Use plain Java with Maven, JDBC and embedded H2. Keep the domain and reservation rules independent of database and interface code.

**Reason:** The project brief explicitly permits plain Java with embedded H2 or SQLite and does not require public hosting or an application server. This keeps the core inventory rules easy to inspect and test.

## ADR-002: Preserve cancellation history

**Decision:** Mark reservations `CANCELLED` instead of deleting them.

**Reason:** This retains an audit trail. All stock calculations must filter to `ACTIVE` reservations only.

## ADR-003: Use inclusive integer day ranges

**Decision:** Represent the brief's `start_day` and `end_day` as integers and treat both endpoints as included.

**Reason:** This matches the supplied specification and makes the required day-by-day capacity rule explicit.

## ADR-004: Enforce capacity in one service operation

**Decision:** Centralize overlap detection and capacity validation in the reservation domain/service layer.

**Reason:** The brief explicitly warns against duplicating overlap logic. Persistence and interface layers must not implement their own variants.

## Known limitation to address

The initial target is a single local process. A later reliability pass must ensure reservation validation and insertion are performed atomically within one database transaction. Multi-process or distributed deployment would require stronger coordination and is not part of the supplied brief.
