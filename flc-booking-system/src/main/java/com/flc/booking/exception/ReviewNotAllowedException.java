package com.flc.booking.exception;

public class ReviewNotAllowedException extends BookingException {
    public ReviewNotAllowedException(String message) {
        super(message);
    }
}
