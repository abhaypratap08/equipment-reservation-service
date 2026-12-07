package com.abhay.reservation.service.exceptions;

public class InsufficientStockException extends ReservationException {

    public InsufficientStockException(String message) {
        super(message);
    }
}
