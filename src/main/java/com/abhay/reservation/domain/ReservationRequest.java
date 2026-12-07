package com.abhay.reservation.domain;

import java.util.Objects;

/**
 * Client request to reserve equipment. A request is not a reservation: it is
 * validated and converted into a {@link Reservation} only after the capacity
 * check succeeds.
 */
public record ReservationRequest(String itemId, int quantity, int startDay, int endDay) {

    public ReservationRequest {
        Objects.requireNonNull(itemId, "Item id must not be null");
    }
}
