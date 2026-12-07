package com.abhay.reservation.service.exceptions;

public class ItemNotFoundException extends ReservationException {

    public ItemNotFoundException(String message) {
        super(message);
    }
}
