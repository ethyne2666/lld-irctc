package com.interview.railwaybooking.strategy;

import com.interview.railwaybooking.model.Seat;

import java.util.List;
import java.util.Optional;

public class FirstFitStrategy implements SeatStrategy{

    @Override
    public Optional<Seat> findSeat(List<Seat> seats, int from, int to) {
        return seats.stream().filter(s-> s.isFree(from ,to)).findFirst();
    }
}
