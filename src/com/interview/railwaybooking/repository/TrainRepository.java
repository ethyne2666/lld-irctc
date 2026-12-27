package com.interview.railwaybooking.repository;

import com.interview.railwaybooking.exception.InvalidRequestException;
import com.interview.railwaybooking.exception.NotFoundException;
import com.interview.railwaybooking.model.SeatClass;
import com.interview.railwaybooking.model.Train;

import java.util.List;
import java.util.Map;

public class TrainRepository {

    private static final TrainRepository INSTANCE = new TrainRepository();

    private final Map<String, Train> trains = Map.of(
            "12309", new Train(
                    "12309",
                    List.of("A", "B", "C", "D"),
                    List.of(0, 440, 640, 1000),
                    Map.of(SeatClass.SL, 2)
            )
    );

    private TrainRepository() {
    }

    // Missing method
    public static TrainRepository getInstance() {
        return INSTANCE;
    }

    public Train get(String number) {

        Train train = number == null
                ? null
                : trains.get(number);

        if (train == null) {
            throw new NotFoundException("Unknown Train " + number);
        }

        return train;
    }

    public List<Train> search(String source, String destination) {

        if (source == null || destination == null) {
            throw new InvalidRequestException(
                    "Source and destination are required");
        }

        return trains.values().stream()
                .filter(t -> t.stops().contains(source)
                        && t.stops().contains(destination)
                        && t.stops().indexOf(source)
                        < t.stops().indexOf(destination))
                .toList();
    }
}