package com.interview.railwaybooking.model;

public class Passenger {
    public final String name;
    public Status status;
    public Seat seat;


    public Passenger(String name) {
        this.name = name;
    }

    @Override
    public String toString(){
        return name + ":" + status + (seat == null ? "" : "(seat" + seat.number + ")");
    }
}
