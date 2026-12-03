package com.example.luggar.reservation.dto;

public record CreateReservationCommand(Long clientId, ReservationRequest request) {
}
