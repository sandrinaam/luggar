package com.example.luggar.reservation;

import com.example.luggar.reservation.availability.AvailabilityCalculator;
import com.example.luggar.reservation.availability.TimeSlot;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AvailabilityCalculatorTest {

    private final AvailabilityCalculator calculator = new AvailabilityCalculator();

    private static LocalDateTime at(int hour) {
        return LocalDateTime.of(2030, 1, 10, hour, 0);
    }

    private static TimeSlot slot(int from, int to, int items) {
        return new TimeSlot(at(from), at(to), items);
    }

    @Test
    @DisplayName("Without reservations occupancy is 0")
    void emptyLocation() {
        assertEquals(0, calculator.peakOccupancy(List.of(), at(10), at(12)));
    }

    @Test
    @DisplayName("Overlapping reservations are getting summed")
    void overlappingSlotsAreSummed() {
        List<TimeSlot> slots = List.of(slot(10, 14, 2), slot(12, 16, 3));

        assertEquals(5, calculator.peakOccupancy(slots, at(9), at(18)));
    }

    @Test
    @DisplayName("Sequential reservations don't get summed")
    void backToBackSlotsAreNotSummed() {
        List<TimeSlot> slots = List.of(slot(10, 12, 2), slot(12, 14, 3));

        assertEquals(3, calculator.peakOccupancy(slots, at(10), at(14)));
    }

    @Test
    @DisplayName("Reservation that ends exactly at the start of the time period, doesn't count")
    void slotsTouchingThePeriodAreIgnored() {
        List<TimeSlot> slots = List.of(slot(8, 10, 4), slot(12, 14, 4));

        assertEquals(0, calculator.peakOccupancy(slots, at(10), at(12)));
    }

    @Test
    @DisplayName("The whole capacity can get exactly filled, but nothing more than that")
    void capacityBoundary() {
        List<TimeSlot> slots = List.of(slot(10, 14, 3));

        assertTrue(calculator.canReserve(slots, at(11), at(13), 2, 5));
        assertFalse(calculator.canReserve(slots, at(11), at(13), 3, 5));
    }
}
