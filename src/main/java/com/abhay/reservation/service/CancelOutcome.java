package com.abhay.reservation.service;

/**
 * Outcome of a cancellation request. Cancellation is idempotent: cancelling an
 * already cancelled reservation returns {@link Status#ALREADY_CANCELLED} without
 * mutating state or releasing stock a second time.
 */
public record CancelOutcome(String reservationId, Status status) {

    public enum Status {
        /** The reservation was ACTIVE and is now CANCELLED; stock was released. */
        CANCELLED,
        /** The reservation was already CANCELLED; nothing changed. */
        ALREADY_CANCELLED
    }
}
