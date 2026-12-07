package com.abhay.reservation.service.exceptions;

/**
 * Thrown only as a programmatic guard; the public cancel API returns
 * {@link com.abhay.reservation.service.CancelOutcome.Status#ALREADY_CANCELLED}
 * instead of throwing, to keep cancellation idempotent and caller-friendly.
 */
public class AlreadyCancelledException extends ReservationException {

    public AlreadyCancelledException(String message) {
        super(message);
    }
}
