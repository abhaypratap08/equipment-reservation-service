package com.abhay.reservation.service;

/**
 * Available units of one equipment item for a single day, after subtracting the
 * quantity of all ACTIVE reservations covering that day. Cancelled reservations
 * are ignored.
 */
public record DayAvailability(int day, int availableQuantity) {
}
