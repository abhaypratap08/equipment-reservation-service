package com.abhay.reservation.domain;

import java.util.Objects;

/**
 * A reservation of {@code quantity} units of an equipment item over an inclusive
 * day range {@code [startDay, endDay]}.
 *
 * <p>Invariants enforced by the compact constructor:
 * <ul>
 *   <li>id and itemId are non-blank</li>
 *   <li>quantity is positive</li>
 *   <li>startDay &lt;= endDay; both endpoints are included in the range</li>
 *   <li>status is non-null</li>
 * </ul>
 *
 * <p>Because the constructor validates, an invalid {@code Reservation} object
 * cannot be constructed, and therefore cannot silently enter storage.
 */
public record Reservation(String id, String itemId, int quantity, int startDay, int endDay,
                          ReservationStatus status) {

    public Reservation {
        Objects.requireNonNull(id, "Reservation id must not be null");
        if (id.isBlank()) {
            throw new IllegalArgumentException("Reservation id must not be blank");
        }
        Objects.requireNonNull(itemId, "Item id must not be null");
        if (itemId.isBlank()) {
            throw new IllegalArgumentException("Item id must not be blank");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive, was " + quantity);
        }
        if (startDay > endDay) {
            throw new IllegalArgumentException("startDay (" + startDay + ") must not be after endDay (" + endDay + ")");
        }
        Objects.requireNonNull(status, "Status must not be null");
    }

    /** True when this reservation is active and consumes stock. */
    public boolean isActive() {
        return status == ReservationStatus.ACTIVE;
    }

    /** True when the inclusive range covers {@code day}. */
    public boolean covers(int day) {
        return day >= startDay && day <= endDay;
    }
}
