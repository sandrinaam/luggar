package com.example.luggar.reservation.availability;

import java.time.LocalDateTime;

public record TimeSlot(LocalDateTime start, LocalDateTime end, int items) {
}
