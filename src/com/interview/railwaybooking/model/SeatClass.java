package com.interview.railwaybooking.model;

public enum SeatClass {

    SL(0.5),
    THREE_AC(1.5);

    public final double ratePerKm;

    SeatClass(double ratePerKm) {
        this.ratePerKm = ratePerKm;
    }
}