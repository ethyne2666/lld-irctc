package com.interview.railwaybooking.model;

import java.util.List;

public class Ticket {

    public final String pnr;
    public final String key;
    public final int from;
    public final int to;
    public final double fare;
    public final List<Passenger> passengers;
    public boolean cancelled;

    private Ticket(Builder b) {
        this.pnr = b.pnr;
        this.key = b.key;
        this.from = b.from;
        this.to = b.to;
        this.fare = b.fare;
        this.passengers = b.passengers;
        this.cancelled = false;
    }

    public static class Builder {

        private String pnr;
        private String key;
        private int from;
        private int to;
        private double fare;
        private List<Passenger> passengers;

        public Builder pnr(String pnr) {
            this.pnr = pnr;
            return this;
        }

        public Builder key(String key) {
            this.key = key;
            return this;
        }

        public Builder segment(int from, int to) {
            this.from = from;
            this.to = to;
            return this;
        }

        public Builder fare(double fare) {
            this.fare = fare;
            return this;
        }

        public Builder passengers(List<Passenger> passengers) {
            this.passengers = passengers;
            return this;
        }

        public Ticket build() {
            return new Ticket(this);
        }
    }
}