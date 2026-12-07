# Domain model

## Entities

### EquipmentItem

- `id`: stable item identifier (`P1`, `T1`, `M1`)
- `name`: equipment name
- `stockQuantity`: total number of units owned; must be greater than zero

### Reservation

- `id`: unique reservation identifier
- `itemId`: equipment item being reserved
- `quantity`: number of units requested; must be greater than zero
- `startDay`: first reserved day; inclusive
- `endDay`: last reserved day; inclusive and not earlier than `startDay`
- `status`: `ACTIVE` or `CANCELLED`

## Relationships

One equipment item can have zero or many reservations. Each reservation refers to exactly one equipment item.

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

1. Equipment identifiers are unique and stock quantity is positive.
2. Reservation identifiers are unique.
3. Every reservation references an existing equipment item.
4. Reservation quantity is positive.
5. `startDay <= endDay`; both endpoints are included.
6. Only active reservations consume inventory.
7. For each item and each day, the sum of active reservation quantities cannot exceed the item's stock quantity.
8. A cancelled reservation remains stored and cannot be cancelled a second time.

## Overlap rule

Two inclusive ranges overlap if and only if:

`newStart <= existingEnd && newEnd >= existingStart`

This correctly treats ranges that touch on one day as overlapping. For example, days 3–5 and 5–7 overlap on day 5.

## Capacity rule

For every day `d` from `startDay` through `endDay`, inclusive:

`activeReservedQuantity(item, d) + requestedQuantity <= item.stockQuantity`

The service must identify the first day that violates this condition and reject the reservation with a readable reason.
