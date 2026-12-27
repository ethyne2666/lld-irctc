package com.interview.railwaybooking.model;

import java.util.List;
import java.util.Map;

public record Train(String number, List<String> stops, List<Integer> km, Map<SeatClass, Integer> seats) {
}