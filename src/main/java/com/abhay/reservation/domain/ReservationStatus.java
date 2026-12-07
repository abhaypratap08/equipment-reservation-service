package com.abhay.reservation.domain;

/**
 * Reservation lifecycle status.
 *
 * <p>Invariant: cancelled reservations remain stored for audit and never consume stock.
 * Only {@link #ACTIVE} reservations count toward concurrent demand.
 */
public enum ReservationStatus {
    ACTIVE,
    CANCELLED
}
