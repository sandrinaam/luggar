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
public class GetOwnerReservationService implements Query<Long, List<ReservationResponse>> {

    private final ReservationMapper reservationMapper;

    private final ReservationRepository reservationRepository;

    public GetOwnerReservationService(ReservationMapper reservationMapper, ReservationRepository reservationRepository) {
        this.reservationMapper = reservationMapper;
        this.reservationRepository = reservationRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseEntity<List<ReservationResponse>> execute(Long ownerId){

        List<ReservationResponse> reservations = reservationRepository.findByStorageLocationOwnerId(ownerId)
                .stream()
                .map(reservationMapper::toResponse)
                .toList();

        return ResponseEntity.ok(reservations);
    }
}
