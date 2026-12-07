# Use cases

## UC-01: Reserve equipment

**Actor:** User through the CLI.

**Inputs:** `itemId`, `quantity`, `startDay`, `endDay`.

**Preconditions:** The local service and repository are available.

**Success flow:**
1. Find the item; reject an unknown ID.
2. Require `quantity > 0`.
3. Require `startDay <= endDay`.
4. For each day `d` from `startDay` through `endDay`, inclusive, sum quantities of `ACTIVE` reservations for the same item that cover `d`.
5. Reject if existing demand plus requested quantity exceeds item stock on any day. Report the first conflicting day and the quantity/capacity context.
6. Persist a new `ACTIVE` reservation atomically and return its ID and details.

**Failure outcomes:** `ITEM_NOT_FOUND`, `INVALID_QUANTITY`, `INVALID_DATE_RANGE`, `INSUFFICIENT_STOCK`, `PERSISTENCE_ERROR`. A persistence failure must not be reported as success.

## UC-02: Cancel reservation

**Actor:** User through the CLI.

**Input:** reservation ID.

**Success flow:**
1. Find the reservation.
2. Require status `ACTIVE`.
3. Update status to `CANCELLED` and persist it.
4. Confirm cancellation. Availability calculations immediately stop counting the cancelled record.

**Repeated request:** If the reservation is already `CANCELLED`, return an already-cancelled result without changing state or inventory again. This makes cancellation idempotent.

**Failure outcomes:** `RESERVATION_NOT_FOUND`, `PERSISTENCE_ERROR`.

## UC-03: Check availability

**Actor:** User through the CLI.

**Inputs:** item ID, start day, end day.

**Success flow:**
1. Find the item.
2. Require `startDay <= endDay`.
3. For every requested day, calculate `stock - sum(active reservation quantities covering that day)`.
4. Return available quantity per day.

**Failure outcomes:** `ITEM_NOT_FOUND`, `INVALID_DATE_RANGE`, `PERSISTENCE_ERROR`.

## Required worked scenarios

1. **Partial overlap:** reserve one M1 microphone for days 2–6, then request one for days 6–9. Refuse the second request on day 6.
2. **Capacity is quantity-based:** two one-unit P1 projector reservations may coexist on the same dates; a third unit must be refused.
3. **Invalid quantity:** zero and negative quantities are refused.
4. **Invalid range:** end day earlier than start day is refused.
5. **Cancellation:** cancelling an active reservation releases its quantity; the record remains `CANCELLED`.
6. **Duplicate cancellation:** a second cancellation returns `RESERVATION_ALREADY_CANCELLED`.
7. **Unknown item/reservation:** return a readable not-found outcome.
