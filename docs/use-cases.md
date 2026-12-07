# Use cases

## UC-01: Reserve equipment

**Actor:** User or client application.

**Inputs:** item ID, quantity, start day, end day.

**Preconditions:** The request is received by the reservation service.

**Success flow:**
1. Confirm that the item exists.
2. Validate quantity is greater than zero.
3. Validate `startDay <= endDay`.
4. For every day in the inclusive requested range, sum quantities from active reservations for the same item that cover that day.
5. Reject if existing demand plus requested quantity exceeds stock on any day.
6. Persist a new `ACTIVE` reservation and return its identifier and details.

**Failure outcomes:**
- Unknown item: `ITEM_NOT_FOUND`.
- Quantity less than or equal to zero: `INVALID_QUANTITY`.
- End day earlier than start day: `INVALID_DATE_RANGE`.
- Capacity exceeded: `INSUFFICIENT_STOCK`, including the conflicting day and available/required quantity where practical.
- Persistence failure: `PERSISTENCE_ERROR`; do not report success.

## UC-02: Cancel reservation

**Actor:** User or client application.

**Input:** reservation ID.

**Preconditions:** The request is received by the service.

**Success flow:**
1. Find the reservation.
2. Confirm that its status is `ACTIVE`.
3. Change status to `CANCELLED` and persist the change.
4. Return confirmation. The cancelled reservation no longer consumes stock.

**Failure outcomes:**
- Unknown reservation: `RESERVATION_NOT_FOUND`.
- Already cancelled reservation: `RESERVATION_ALREADY_CANCELLED`.
- Persistence failure: `PERSISTENCE_ERROR`.

## UC-03: Check availability

**Actor:** User or client application.

**Inputs:** item ID, start day, end day.

**Preconditions:** The request is received by the service.

**Success flow:**
1. Confirm that the item exists.
2. Validate `startDay <= endDay`.
3. For each requested day, calculate stock minus the sum of quantities in active reservations covering that day.
4. Return available quantity for every day in the requested range.

**Failure outcomes:**
- Unknown item: `ITEM_NOT_FOUND`.
- End day earlier than start day: `INVALID_DATE_RANGE`.
- Persistence failure: `PERSISTENCE_ERROR`.

## Acceptance scenarios from the brief

1. A microphone reservation for days 2–6 causes a second one-unit request for days 6–9 to be rejected on day 6.
2. Two separate one-unit projector reservations may coexist over the same dates because projector stock is two.
3. A reservation with quantity zero or a negative quantity is rejected.
4. A reservation whose end day is before its start day is rejected.
5. Cancelling an active reservation immediately releases its quantity for availability and future reservations.
