package com.interview.railwaybooking.exception;

public class InvalidRequestException extends BookingException{
    public InvalidRequestException(String message){
        super(message);
    }
}
