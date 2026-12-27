package com.interview.railwaybooking.model;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

public class Inventory {
    public record Waiting(Ticket ticket , Passenger passenger){

    }

    public final List<Seat> seats;
    public final List<Waiting> queue = new ArrayList<>();

    public Inventory(int seatCount) {
        seats = IntStream.rangeClosed(1,seatCount).mapToObj(Seat::new).toList();
    }

}
