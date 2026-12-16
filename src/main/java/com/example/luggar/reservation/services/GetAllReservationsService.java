package com.example.luggar.reservation.services;

import com.example.luggar.common.Query;
import com.example.luggar.reservation.ReservationMapper;
import com.example.luggar.reservation.ReservationRepository;
import com.example.luggar.reservation.dto.ReservationResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class GetAllReservationsService implements Query<Void, List<ReservationResponse>> {

    private final ReservationRepository reservationRepository;
    private final ReservationMapper reservationMapper;

    public GetAllReservationsService(ReservationRepository reservationRepository,
                                     ReservationMapper reservationMapper) {
        this.reservationRepository = reservationRepository;
        this.reservationMapper = reservationMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseEntity<List<ReservationResponse>> execute(Void input) {
        return ResponseEntity.ok(reservationRepository.findAll().stream()
                .map(reservationMapper::toResponse)
                .toList());
    }
}
