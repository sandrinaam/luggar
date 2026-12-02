package com.example.luggar.reservation.availability;

import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Component
public class AvailabilityCalculator {

    public int peakOccupancy(List<TimeSlot> slots, LocalDateTime from, LocalDateTime to) {
        record Event(LocalDateTime time, int delta) {
        }
        List<Event> events = new ArrayList<>();

        for (TimeSlot s : slots) {
            if (s.start().isBefore(to) && s.end().isAfter(from)) {
                events.add(new Event(s.start().isBefore(from) ? from : s.start(), s.items()));
                events.add(new Event(s.end().isAfter(to) ? to : s.end(), -s.items()));
            }
        }

        events.sort(Comparator.comparing(Event::time).thenComparingInt(Event::delta));
        int current = 0, peak = 0;
        for (Event e : events) {
            current += e.delta();
            peak = Math.max(peak, current);
        }
        return peak;
    }

    public boolean canReserve(List<TimeSlot> existing, LocalDateTime from, LocalDateTime to, int items, int capacity) {
        return peakOccupancy(existing, from, to) + items <= capacity;
    }
}
