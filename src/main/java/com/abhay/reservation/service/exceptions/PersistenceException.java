package com.abhay.reservation.service.exceptions;

public class PersistenceException extends ReservationException {

    public PersistenceException(String message) {
        super(message);
    }

    public PersistenceException(String message, Throwable cause) {
        super(message, cause);
    }
}
