package com.interview.railwaybooking;

import com.interview.railwaybooking.exception.*;
import com.interview.railwaybooking.model.SeatClass;
import com.interview.railwaybooking.model.Status;
import com.interview.railwaybooking.model.Ticket;
import com.interview.railwaybooking.repository.TrainRepository;
import com.interview.railwaybooking.service.BookingService;
import com.interview.railwaybooking.strategy.FirstFitStrategy;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class Main {
    static final LocalDate DATE = LocalDate.now().plusDays(1);
    static BookingService service;

    static void reset() {
        service = new BookingService(new FirstFitStrategy());
    }

    static Ticket book(String from, String to, int count) {
        return service.book("12309", DATE, SeatClass.SL, from, to,
                Collections.nCopies(count, "Ravi"));
    }

    static Status status(Ticket t) {
        return t.passengers.get(0).status;
    }

    static void check(String name, boolean ok) {
        System.out.println((ok ? "PASS  " : "FAIL  ") + name);
    }

    // True if the action throws the expected exception; prints its message
    static boolean fails(Class<? extends BookingException> expected, Runnable action) {
        try {
            action.run();
            return false;
        } catch (BookingException e) {
            System.out.println("      " + e.getClass().getSimpleName() + ": " + e.getMessage());
            return expected.isInstance(e);
        }
    }

    static boolean tryCancel(String pnr) {
        try {
            service.cancel(pnr);
            return true;
        } catch (AlreadyCancelledException e) {
            return false;
        }
    }

    public static void main(String[] args) {
        reset();
        check("Search train", TrainRepository.getInstance().search("A", "D").size() == 1);
        Ticket first = book("A", "C", 1);
        Ticket second = book("C", "D", 1);
        check("Same seat reused", first.passengers.get(0).seat == second.passengers.get(0).seat);
        System.out.println("      " + service.status(first.pnr));

        reset();
        Ticket cnf = book("A", "D", 2);
        Ticket rac = book("A", "D", 1);
        Ticket wl = book("A", "D", 1);
        check("Full train gives RAC then WL", status(rac) == Status.RAC && status(wl) == Status.WL);
        check("Reject after WL is full",
                fails(NotSeatsException.class, () -> book("A", "D", 1)));
        service.cancel(cnf.pnr);
        check("Cancel promotes RAC and WL", status(rac) == Status.CNF && status(wl) == Status.CNF);
        check("Cancel twice fails",
                fails(AlreadyCancelledException.class, () -> service.cancel(cnf.pnr)));

        check("Unknown PNR fails",
                fails(NotFoundException.class, () -> service.cancel("PNR0")));
        check("Wrong direction fails",
                fails(InvalidRequestException.class, () -> book("C", "A", 1)));
        check("7 passengers fail",
                fails(InvalidRequestException.class, () -> book("A", "D", 7)));
        check("Missing station fails",
                fails(InvalidRequestException.class, () -> book(null, "D", 1)));

        boolean oneSeat = true;
        boolean oneCancel = true;
        for (int i = 0; i < 100; i++) {
            reset();
            book("A", "D", 1); // one seat left
            var a = CompletableFuture.supplyAsync(() -> book("A", "D", 1));
            var b = CompletableFuture.supplyAsync(() -> book("A", "D", 1));
            Ticket x = a.join();
            Ticket y = b.join();
            oneSeat &= (status(x) == Status.CNF) ^ (status(y) == Status.CNF);

            var c = CompletableFuture.supplyAsync(() -> tryCancel(x.pnr));
            var d = CompletableFuture.supplyAsync(() -> tryCancel(x.pnr));
            oneCancel &= c.join() ^ d.join();
        }
        check("Two users, last seat: one gets it", oneSeat);
        check("Two users cancel same PNR: one succeeds", oneCancel);
    }
}
