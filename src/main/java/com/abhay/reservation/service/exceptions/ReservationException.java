package com.abhay.reservation.service.exceptions;

/**
 * Base exception for the reservation domain. Exceptions are thrown, rolled
 * back, and reported at the entry point; they are never swallowed silently
 * inside the service.
 */
public class ReservationException extends RuntimeException {

    public ReservationException(String message) {
        super(message);
    }

    public ReservationException(String message, Throwable cause) {
        super(message, cause);
    }
}
