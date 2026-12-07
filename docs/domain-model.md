# Domain model

## Entities

### EquipmentItem

- `id`: stable identifier (`P1`, `T1`, `M1`)
- `name`: equipment name
- `stockQuantity`: total owned units; must be positive

### Reservation

- `id`: unique reservation identifier
- `itemId`: exactly one existing equipment item
- `quantity`: requested units; must be positive
- `startDay`: first reserved day; inclusive
- `endDay`: last reserved day; inclusive and not earlier than `startDay`
- `status`: `ACTIVE` or `CANCELLED`

## Relationships

One equipment item has zero or more reservations. Every reservation references exactly one equipment item.

```mermaid
classDiagram
    class EquipmentItem {
        +String id
        +String name
        +int stockQuantity
    }
    class Reservation {
        +String id
        +String itemId
        +int quantity
        +int startDay
        +int endDay
        +ReservationStatus status
    }
    class ReservationStatus {
        <<enumeration>>
        ACTIVE
        CANCELLED
    }
    EquipmentItem "1" --> "0..*" Reservation : has
    Reservation --> ReservationStatus : status
```

## Invariants

1. Equipment IDs are unique and stock is positive.
2. Reservation IDs are unique.
3. Every reservation references an existing item.
4. Reservation quantity is positive.
5. `startDay <= endDay`; both endpoints are included.
6. Only `ACTIVE` reservations consume stock.
7. For each item and day, active reserved quantity never exceeds stock.
8. A cancelled reservation remains stored. Repeated cancellation is idempotent and cannot release stock more than once.

## Overlap predicate

Two inclusive ranges overlap if and only if:

`newStart <= existingEnd && newEnd >= existingStart`

For example, days 3–5 and 5–7 overlap on day 5. Days 3–5 and 6–7 do not overlap.

## Capacity invariant

For every day `d` in the requested inclusive range:

`sum(active quantities for same item covering d) + requestedQuantity <= item.stockQuantity`

The reservation service must report the first day that violates the invariant. Checking only the first requested day is incorrect.
