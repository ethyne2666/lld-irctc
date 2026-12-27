package com.interview.railwaybooking.model;

import java.util.BitSet;

public class Seat {

    public final int number;
    private final BitSet occupied = new BitSet();

    public Seat(int number) {
        this.number = number;
    }

    public boolean isFree(int from, int to) {
        return occupied.get(from, to).isEmpty();
    }

    public void occupy(int from, int to) {
        occupied.set(from, to);
    }

    public void release(int from, int to) {
        occupied.clear(from, to);
    }
}