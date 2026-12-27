package com.interview.railwaybooking.exception;

public class AlreadyCancelledException extends BookingException{
    public AlreadyCancelledException(String message) {
        super(message);
    }
}
