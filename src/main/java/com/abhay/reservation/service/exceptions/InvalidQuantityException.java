package com.abhay.reservation.service.exceptions;

public class InvalidQuantityException extends ReservationException {

    public InvalidQuantityException(String message) {
        super(message);
    }
}
