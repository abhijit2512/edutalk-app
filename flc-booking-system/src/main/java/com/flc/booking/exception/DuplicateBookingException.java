package com.flc.booking.exception;

public class DuplicateBookingException extends BookingException {
    public DuplicateBookingException(String message) {
        super(message);
    }
}
