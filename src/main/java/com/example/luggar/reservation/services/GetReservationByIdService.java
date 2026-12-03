package com.example.luggar.reservation.services;

import com.example.luggar.common.Query;
import com.example.luggar.reservation.Reservation;
import com.example.luggar.reservation.ReservationMapper;
import com.example.luggar.reservation.ReservationRepository;
import com.example.luggar.reservation.ReservationValidator;
import com.example.luggar.reservation.dto.ReservationResponse;
import com.example.luggar.security.CurrentUser;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GetReservationByIdService implements Query<Long, ReservationResponse> {

    private final ReservationMapper reservationMapper;
    private final ReservationRepository reservationRepository;
    private final CurrentUser currentUser;
    private final ReservationValidator reservationValidator;

    public GetReservationByIdService(CurrentUser currentUser, ReservationMapper reservationMapper, ReservationRepository reservationRepository, ReservationValidator reservationValidator) {
        this.currentUser = currentUser;
        this.reservationMapper = reservationMapper;
        this.reservationRepository = reservationRepository;
        this.reservationValidator = reservationValidator;
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseEntity<ReservationResponse> execute(Long id){
        Reservation reservation = reservationRepository.findReservationByIdOrThrow(id);
        reservationValidator.validateCanView(reservation, currentUser.id());

        ReservationResponse response = reservationMapper.toResponse(reservation);

        return ResponseEntity.ok(response);
    }
}
