package com.interview.railwaybooking.service;

import com.interview.railwaybooking.exception.AlreadyCancelledException;
import com.interview.railwaybooking.exception.InvalidRequestException;
import com.interview.railwaybooking.exception.NotFoundException;
import com.interview.railwaybooking.exception.NotSeatsException;
import com.interview.railwaybooking.model.*;
import com.interview.railwaybooking.repository.TrainRepository;
import com.interview.railwaybooking.strategy.SeatStrategy;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class BookingService {

    private static final int RAC_LIMIT = 1;
    private static final int WL_LIMIT = 1;

    private final TrainRepository trains = TrainRepository.getInstance();
    private final SeatStrategy strategy;
    private final Map<String, Inventory> inventories = new ConcurrentHashMap<>();
    private final Map<String, Ticket> tickets = new ConcurrentHashMap<>();
    private final AtomicInteger pnrCounter = new AtomicInteger(1000);

    public BookingService(SeatStrategy strategy) {
        this.strategy = strategy;
    }

    public Ticket book(String trainNo, LocalDate date, SeatClass seatClass, String source, String destination, List<String> names) {

        if (names == null || names.isEmpty() || names.size() > 6) {
            throw new InvalidRequestException("Passengers must be 1 to 6");
        }

        if (names.stream().anyMatch(n -> n == null || n.isBlank())) {
            throw new InvalidRequestException("Passenger name is required");
        }

        Train train = trains.get(trainNo);

        int from = stopIndex(train, source);
        int to = stopIndex(train, destination);

        Inventory inventory = inventory(train, date, seatClass, from, to);

        int distance = train.km().get(to) - train.km().get(from);

        Ticket ticket = new Ticket.Builder()
                .pnr("PNR" + pnrCounter.incrementAndGet())
                .key(key(trainNo, date, seatClass))
                .segment(from, to)
                .fare(distance * seatClass.ratePerKm * names.size())
                .passengers(names.stream().map(Passenger::new).toList())
                .build();

        synchronized (inventory) {

            for (Passenger p : ticket.passengers) {

                Inventory.Waiting entry = new Inventory.Waiting(ticket, p);

                if (confirm(inventory, entry)) {
                    continue;
                }

                if (inventory.queue.size() >= RAC_LIMIT + WL_LIMIT) {

                    release(inventory, ticket);
                    label(inventory);

                    throw new NotSeatsException("No seat, RAC or WL left");
                }

                inventory.queue.add(entry);
                label(inventory);
            }

            tickets.put(ticket.pnr, ticket);
        }

        return ticket;
    }

    public void cancel(String pnr) {

        Ticket ticket = find(pnr);
        Inventory inventory = inventories.get(ticket.key);

        synchronized (inventory) {

            if (ticket.cancelled) {
                throw new AlreadyCancelledException("Already cancelled: " + pnr);
            }

            release(inventory, ticket);

            ticket.passengers.forEach(p -> {
                p.status = Status.CANCELLED;
                p.seat = null;
            });

            ticket.cancelled = true;

            inventory.queue.removeIf(entry -> confirm(inventory, entry));

            label(inventory);
        }
    }

    public String status(String pnr) {

        Ticket ticket = find(pnr);

        synchronized (inventories.get(ticket.key)) {
            return pnr + " Rs." + ticket.fare + " " + ticket.passengers;
        }
    }

    public long availableSeats(String trainNo, LocalDate date, SeatClass seatClass, String source, String destination) {

        Train train = trains.get(trainNo);

        int from = stopIndex(train, source);
        int to = stopIndex(train, destination);

        Inventory inventory = inventory(train, date, seatClass, from, to);

        synchronized (inventory) {
            return inventory.seats.stream()
                    .filter(s -> s.isFree(from, to))
                    .count();
        }
    }

    private boolean confirm(Inventory inventory, Inventory.Waiting entry) {

        Ticket t = entry.ticket();

        Seat seat = strategy.findSeat(inventory.seats, t.from, t.to).orElse(null);

        if (seat == null) {
            return false;
        }

        seat.occupy(t.from, t.to);

        entry.passenger().seat = seat;
        entry.passenger().status = Status.CNF;

        return true;
    }

    private void release(Inventory inventory, Ticket ticket) {

        inventory.queue.removeIf(entry -> entry.ticket() == ticket);

        ticket.passengers.stream()
                .filter(p -> p.seat != null)
                .forEach(p -> {
                    p.seat.release(ticket.from, ticket.to);
                    p.seat = null;
                });
    }

    private void label(Inventory inventory) {

        for (int i = 0; i < inventory.queue.size(); i++) {
            inventory.queue.get(i).passenger().status =
                    i < RAC_LIMIT ? Status.RAC : Status.WL;
        }
    }

    private int stopIndex(Train train, String station) {

        int index = station == null ? -1 : train.stops().indexOf(station);

        if (index < 0) {
            throw new InvalidRequestException("Train does not stop at: " + station);
        }

        return index;
    }

    private Inventory inventory(Train train, LocalDate date, SeatClass seatClass, int from, int to) {

        if (from >= to) {
            throw new InvalidRequestException("Wrong direction");
        }

        if (date == null || date.isBefore(LocalDate.now())) {
            throw new InvalidRequestException("Invalid date: " + date);
        }

        Integer count = seatClass == null ? null : train.seats().get(seatClass);

        if (count == null) {
            throw new InvalidRequestException("Class not on this train");
        }

        return inventories.computeIfAbsent(
                key(train.number(), date, seatClass),
                k -> new Inventory(count)
        );
    }

    private String key(String trainNo, LocalDate date, SeatClass seatClass) {
        return trainNo + "|" + date + "|" + seatClass;
    }

    private Ticket find(String pnr) {

        Ticket ticket = pnr == null ? null : tickets.get(pnr);

        if (ticket == null) {
            throw new NotFoundException("Unknown PNR: " + pnr);
        }

        return ticket;
    }
}